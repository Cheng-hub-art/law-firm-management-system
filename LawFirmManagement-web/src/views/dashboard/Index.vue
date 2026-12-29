<template>
  <el-main :style="{ height: mianHeight + 'px' }">
    <!-- 数量统计 -->
    <el-row
      :gutter="20"
      type="flex"
      justify="center"
      style="margin-bottom: 40px"
    >
      <el-col :span="6">
        <div class="show-header" style="background: rgb(45, 183, 245)">
          <div class="show-num">{{ userTotal }}</div>
          <div class="bottom-text">用户总数</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="show-header" style="background: rgb(237, 64, 20)">
          <div class="show-num">{{ lawyerTotal }}</div>
          <div class="bottom-text">律师总数</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="show-header">
          <div class="show-num">{{ contractTotal }}</div>
          <div class="bottom-text">合同总数</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="show-header" style="background: rgb(255, 153, 0)">
          <div class="show-num">{{ invoiceTotal }}</div>
          <div class="bottom-text">开票总额(元)</div>
        </div>
      </el-col>
    </el-row>
    <div style="display: flex;">
      <el-card style="flex: 1;">
        <template #header>
          <div class="card-header">
            <span style="color: #000000; font-weight: 600; margin-bottom: 10px">近六个月合同签订趋势</span>
          </div>
        </template>
        <div ref="myChart" :style="{ width: '100%', height: '300px' }"></div>
      </el-card>
      <el-card style="margin-left: 20px;flex: 1;">
        <template #header>
          <div class="card-header">
            <span style="color: #000000; font-weight: 600; margin-bottom: 10px">案件类型分布</span>
          </div>
        </template>
        <div ref="myChart1" :style="{ width: '100%', height: '300px' }"></div>
      </el-card>
      <el-card style="margin-left: 20px;flex: 1;">
        <template #header>
          <div class="card-header">
            <span style="color: #000000; font-weight: 600; margin-bottom: 10px">律师承办案件排行</span>
          </div>
        </template>
        <div ref="myChart2" :style="{ width: '100%', height: '300px' }"></div>
      </el-card>
    </div>
    <el-card class="box-card" style="margin-top: 30px">
      <div slot="header" class="clearfix">
        <span style="color: #000000; font-weight: 600; margin-bottom: 10px"
        >公告列表</span
        >
        <el-divider></el-divider>
      </div>
      <div class="text item">
        <span style="font-weight: 600; font-size: 14px">放假通知</span
        ><span style="margin-left: 30px; font-size: 14px"
      >放假时间为 2025-04-04放到 2025-04-06，大家关好门窗。</span
      >
        <el-divider></el-divider>
      </div>
      <div class="text item">
        <span style="font-weight: 600; font-size: 14px">放假通知</span
        ><span style="margin-left: 30px; font-size: 14px"
      >放假时间为 2025-04-04放到 2025-04-06，大家关好门窗。</span
      >
        <el-divider></el-divider>
      </div>
      <div class="text item">
        <span style="font-weight: 600; font-size: 14px">放假通知</span
        ><span style="margin-left: 30px; font-size: 14px"
      >放假时间为 2025-04-04放到 2025-04-06，大家关好门窗。</span
      >
        <el-divider></el-divider>
      </div>
    </el-card>
  </el-main>
</template>
<script setup lang='ts'>
import { ref, nextTick, onMounted } from 'vue'
import useInstance from '@/hooks/useInstance'
import { getListApi as getUserListApi } from '@/api/user/index.ts'
import { getListApi as getLawyerListApi } from '@/api/lawyer/index.ts'
import { getContractListApi, invoiceDetailApi } from '@/api/contract/index.ts'
import type { Contract } from '@/api/contract/ContractModel.ts'

const mianHeight = ref(0)
const { global } = useInstance()
const myChart = ref<HTMLElement>()
const myChart1 = ref<HTMLElement>()
const myChart2 = ref<HTMLElement>()

// 卡片统计数据
const userTotal = ref(0)
const lawyerTotal = ref(0)
const contractTotal = ref(0)
const invoiceTotal = ref(0)
// 合同全量数据(图表前端聚合用)
const contractList = ref<Contract[]>([])

// 案件类型字典
const contractTypeDict = [
  { value: 1, label: '民事' },
  { value: 2, label: '刑事' },
  { value: 3, label: '行政' },
  { value: 4, label: '法援' },
  { value: 5, label: '仲裁' },
  { value: 6, label: '法律顾问' },
  { value: 7, label: '专项法律服务' },
  { value: 8, label: '刑事附带民事' },
]

// 近六个月月份标签(如 2026-03)
const lastSixMonths = () => {
  const months: string[] = []
  const now = new Date()
  for (let i = 5; i >= 0; i--) {
    const d = new Date(now.getFullYear(), now.getMonth() - i, 1)
    months.push(`${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`)
  }
  return months
}

// 合同日期转月份(2026-08)
const monthOf = (d: any) => (d ? String(d).substring(0, 7) : '')

// 加载统计数据
const loadData = async () => {
  // 用户总数
  try {
    const res = await getUserListApi({ phone: '', nickName: '', currentPage: 1, pageSize: 1, total: 0 })
    if (res && res.code == 200) userTotal.value = res.data.total
  } catch (e) {}
  // 律师总数
  try {
    const res = await getLawyerListApi({ currentPage: 1, pageSize: 1, name: '', total: 0 })
    if (res && res.code == 200) lawyerTotal.value = res.data.total
  } catch (e) {}
  // 合同全量列表(取total和明细)
  try {
    const res = await getContractListApi({ pageNum: 1, pageSize: 9999, total: 0 })
    if (res && res.code == 200) {
      contractList.value = res.data.records || []
      contractTotal.value = res.data.total
    }
  } catch (e) {}
  // 开票总额(发票明细的总计行)
  try {
    const res = await invoiceDetailApi({})
    if (res && res.code == 200) {
      const rows = res.data || []
      const totalRow = rows.find((row: any) => row.month == null && row.lawyerId == null)
      invoiceTotal.value = totalRow ? totalRow.invoiceAmount || 0 : 0
    }
  } catch (e) {}
}

// 柱状图: 近六个月合同签订趋势(合同数+金额双轴)
const charts1 = () => {
  if (!myChart.value) return
  const echartInstance = global.$echarts.init(myChart.value)
  const months = lastSixMonths()
  const counts = months.map(
    (m) => contractList.value.filter((c) => monthOf(c.contractDate) === m).length
  )
  const amounts = months.map((m) =>
    contractList.value
      .filter((c) => monthOf(c.contractDate) === m)
      .reduce((sum, c) => sum + (Number(c.contractAmount) || 0), 0)
  )
  echartInstance.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['合同数', '合同金额'] },
    xAxis: { type: 'category', data: months },
    yAxis: [
      { type: 'value', name: '合同数', minInterval: 1 },
      { type: 'value', name: '金额(元)' },
    ],
    series: [
      { name: '合同数', type: 'bar', data: counts, itemStyle: { color: '#409eff' } },
      { name: '合同金额', type: 'line', yAxisIndex: 1, data: amounts, itemStyle: { color: '#ff9900' } },
    ],
  })
}

// 饼图: 案件类型分布
const charts2 = () => {
  if (!myChart1.value) return
  const echartInstance = global.$echarts.init(myChart1.value)
  const data = contractTypeDict
    .map((t) => ({
      name: t.label,
      value: contractList.value.filter((c) => c.contractType == t.value).length,
    }))
    .filter((d) => d.value > 0)
  echartInstance.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} 件 ({d}%)',
    },
    legend: {
      orient: 'vertical',
      left: 'left',
    },
    series: [
      {
        name: '案件类型',
        type: 'pie',
        radius: '50%',
        data: data,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)',
          },
        },
      },
    ],
  })
}

// 环形图: 律师承办案件排行(前10)
const charts3 = () => {
  if (!myChart2.value) return
  const echartInstance = global.$echarts.init(myChart2.value)
  const countMap: Record<string, number> = {}
  contractList.value.forEach((c) => {
    const name = c.lawyerName || '未知律师'
    countMap[name] = (countMap[name] || 0) + 1
  })
  const data = Object.entries(countMap)
    .map(([name, value]) => ({ name, value }))
    .sort((a, b) => b.value - a.value)
    .slice(0, 10)
  echartInstance.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} 件 ({d}%)',
    },
    legend: {
      top: '5%',
      left: 'center',
    },
    series: [
      {
        name: '承办案件数',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        label: {
          show: false,
          position: 'center',
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '30',
            fontWeight: 'bold',
          },
        },
        labelLine: {
          show: false,
        },
        data: data,
      },
    ],
  })
}

onMounted(async () => {
  await loadData()
  nextTick(() => {
    charts1()
    charts2()
    charts3()
    mianHeight.value = window.innerHeight - 100
  })
})
</script>
<style scoped lang='scss'>
.bottom-text {
  bottom: 0;
  width: 100%;
  background: rgba(0, 0, 0, 0.1);
  height: 25px;
  line-height: 25px;
  text-align: center;
  position: absolute;
  font-weight: 600;
}
.show-header {
  background: #00c0ef;
  color: #fff;
  height: 80px;
  border-radius: 5px;
  position: relative;
}
.show-num {
  font-size: 38px;
  font-weight: 600;
  padding: 5px;
}
</style>
