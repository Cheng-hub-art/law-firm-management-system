<template>
  <el-main>
    <!-- 搜索栏 -->
    <el-form :model="searchParm" :inline="true" size="default">
      <el-form-item>
        <el-input v-model="searchParm.contractNo" placeholder="请输入合同号"></el-input>
      </el-form-item>
      <el-form-item>
        <el-input v-model="searchParm.clientName" placeholder="请输入委托人"></el-input>
      </el-form-item>
      <el-form-item>
        <LawyerSelect v-model="searchParm.lawyerId" width="180px"></LawyerSelect>
      </el-form-item>
      <el-form-item>
        <el-select v-model="searchParm.contractType" placeholder="案件类型" clearable style="width: 150px">
          <el-option v-for="item in contractTypeDict" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-select v-model="searchParm.billingType" placeholder="收费方式" clearable style="width: 130px">
          <el-option label="开发票" :value="1" />
          <el-option label="开收据" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-select v-model="searchParm.status" placeholder="合同状态" clearable style="width: 130px">
          <el-option label="待主任填写" :value="0" />
          <el-option label="履行中" :value="1" />
          <el-option label="已变更" :value="2" />
          <el-option label="已解除" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD" start-placeholder="开始日期" end-placeholder="结束日期" style="width: 240px"></el-date-picker>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="searchBtn">搜索</el-button>
        <el-button icon="Close" @click="resetBtn" type="danger" plain>重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column prop="contractNo" label="合同号" align="center" width="150" />
      <el-table-column prop="contractDate" label="领用日期" align="center" width="110">
        <template #default="scope">{{ fmtDate(scope.row.contractDate) }}</template>
      </el-table-column>
      <el-table-column prop="clientName" label="委托人" align="center" width="110" />
      <el-table-column prop="lawyerName" label="经办律师" align="center" width="100" />
      <el-table-column prop="contractType" label="案件类型" align="center" width="120">
        <template #default="scope">{{ contractTypeName(scope.row.contractType) }}</template>
      </el-table-column>
      <el-table-column prop="billingType" label="收费方式" align="center" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.billingType == 1" type="success" effect="dark">开发票</el-tag>
          <el-tag v-else-if="scope.row.billingType == 2" type="warning" effect="dark">开收据</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="contractAmount" label="合同金额" align="center" width="110" />
      <el-table-column prop="manageFee" label="管理费" align="center" width="100" />
      <el-table-column prop="caseAmount" label="收案金额" align="center" width="110" />
      <el-table-column prop="status" label="状态" align="center" width="110">
        <template #default="scope">
          <el-tag :type="statusTagType(scope.row.status)" effect="dark">{{ statusName(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="isReturned" label="是否交回" align="center" width="90">
        <template #default="scope">
          <el-tag v-if="scope.row.isReturned == 1" type="success" effect="dark">已交回</el-tag>
          <span v-else style="color: #909399">未交回</span>
        </template>
      </el-table-column>
      <el-table-column v-if="global.$hasPerm(['sys:contract:detail', 'sys:contract:delete'])" label="操作" align="center" width="200">
        <template #default="scope">
          <el-button v-if="global.$hasPerm(['sys:contract:detail'])" type="primary" size="small" icon="View" @click="detailBtn(scope.row)">详情</el-button>
          <el-button v-if="global.$hasPerm(['sys:contract:delete'])" type="danger" size="small" icon="Delete" @click="deleteBtn(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      @size-change="sizeChange"
      @current-change="currentChange"
      :current-page.sync="searchParm.pageNum"
      :page-sizes="[10, 20, 30, 50]"
      :page-size="searchParm.pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="searchParm.total"
      background
      style="margin-top: 10px"
    >
    </el-pagination>

    <!-- 详情弹窗 -->
    <SysDialog :title="detailDialog.dialog.title" :width="detailDialog.dialog.width" :height="detailDialog.dialog.height" :visible="detailDialog.dialog.visible" :show-confirm="false" cancel-text="关闭" @on-close="detailDialog.onClose">
      <template #content>
        <el-descriptions :column="3" border size="default">
          <el-descriptions-item label="合同号">{{ detailData.contract?.contractNo }}</el-descriptions-item>
          <el-descriptions-item label="领用日期">{{ fmtDate(detailData.contract?.contractDate) }}</el-descriptions-item>
          <el-descriptions-item label="经办律师">{{ detailData.contract?.lawyerName }}</el-descriptions-item>
          <el-descriptions-item label="委托人">{{ detailData.contract?.clientName }}</el-descriptions-item>
          <el-descriptions-item label="委托人电话">{{ detailData.contract?.clientPhone }}</el-descriptions-item>
          <el-descriptions-item label="案件类型">{{ contractTypeName(detailData.contract?.contractType) }}</el-descriptions-item>
          <el-descriptions-item label="案由" :span="3">{{ detailData.contract?.caseCause || '—' }}</el-descriptions-item>
          <el-descriptions-item label="收费方式">
            <el-tag v-if="detailData.contract?.billingType == 1" type="success" effect="dark">开发票</el-tag>
            <el-tag v-else-if="detailData.contract?.billingType == 2" type="warning" effect="dark">开收据</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="合同金额">{{ detailData.contract?.contractAmount }}</el-descriptions-item>
          <el-descriptions-item label="管理费">{{ detailData.contract?.manageFee }}</el-descriptions-item>
          <el-descriptions-item label="收案金额">{{ detailData.contract?.caseAmount }}</el-descriptions-item>
          <el-descriptions-item label="缴费时间">{{ fmtDate(detailData.contract?.payTime) || '—' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusTagType(detailData.contract?.status || 0)" effect="dark">{{ statusName(detailData.contract?.status || 0) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="是否交回">
            <el-tag v-if="detailData.contract?.isReturned == 1" type="success" effect="dark">已交回</el-tag>
            <span v-else>未交回</span>
          </el-descriptions-item>
          <el-descriptions-item label="交回日期">{{ fmtDate(detailData.contract?.returnDate) || '—' }}</el-descriptions-item>
          <el-descriptions-item label="解除合同附件">
            <el-link v-if="detailData.contract?.terminateFileUrl" type="primary" :href="getFileUrl(detailData.contract?.terminateFileUrl)" target="_blank">查看附件</el-link>
            <span v-else>无</span>
          </el-descriptions-item>
          <el-descriptions-item label="收回合同PDF">
            <el-link v-if="detailData.contract?.returnPdfUrl" type="primary" :href="getFileUrl(detailData.contract?.returnPdfUrl)" target="_blank">查看PDF</el-link>
            <span v-else>无</span>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="3">{{ detailData.contract?.remark || '—' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">变更历史</el-divider>
        <el-table :data="detailData.changeList || []" border size="small">
          <el-table-column prop="changeType" label="变更类型" align="center" width="110">
            <template #default="scope">
              <el-tag v-if="scope.row.changeType == 1" type="success" effect="dark">追加律师费</el-tag>
              <el-tag v-else-if="scope.row.changeType == 2" type="warning" effect="dark">退律师费</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="changeAmount" label="律师费变更金额" align="center" width="130" />
          <el-table-column prop="manageFeeChange" label="管理费变更金额" align="center" width="130" />
          <el-table-column prop="situationDesc" label="情况说明" align="center" />
          <el-table-column prop="situationFileUrl" label="附件" align="center" width="100">
            <template #default="scope">
              <el-link v-if="scope.row.situationFileUrl" type="primary" :href="getFileUrl(scope.row.situationFileUrl)" target="_blank">查看</el-link>
              <span v-else style="color: #909399">无</span>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="变更时间" align="center" width="170">
            <template #default="scope">{{ fmtDate(scope.row.createTime) }}</template>
          </el-table-column>
        </el-table>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import SysDialog from "@/components/SysDialog.vue";
import LawyerSelect from "@/components/LawyerSelect.vue";
import useDialog from "@/hooks/useDialog";
import useInstance from "@/hooks/useInstance";
import {
  deleteContractApi,
  getContractDetailApi,
  getContractListApi,
} from "@/api/contract/index.ts";
import type { Contract, ContractDetail } from "@/api/contract/ContractModel.ts";

const { global } = useInstance();

// 案件类型字典
const contractTypeDict = [
  { value: 1, label: "民事" },
  { value: 2, label: "刑事" },
  { value: 3, label: "行政" },
  { value: 4, label: "法援" },
  { value: 5, label: "仲裁" },
  { value: 6, label: "法律顾问" },
  { value: 7, label: "专项法律服务" },
  { value: 8, label: "刑事附带民事" },
];
const contractTypeName = (v: number | undefined) => contractTypeDict.find((x) => x.value == v)?.label || "";

// 状态字典
const statusName = (v: number) => ["待主任填写", "履行中", "已变更", "已解除"][v] || "";
const statusTagType = (v: number) => ["info", "success", "warning", "danger"][v] || "info";

// 日期格式化显示
const fmtDate = (d: any) => (d ? String(d).substring(0, 10) : "");

// 文件地址拼接
const getFileUrl = (url?: string) => (url ? process.env.BASE_API + url : "");

// 表格高度
const tableHeight = ref(0);

// 搜索参数
const searchParm = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  contractNo: "",
  clientName: "",
  lawyerId: undefined as number | undefined,
  contractType: "" as number | "",
  billingType: "" as number | "",
  status: "" as number | "",
  startDate: "",
  endDate: "",
});
// 日期范围
const dateRange = ref<[string, string] | null>(null);
// 表格数据
const tableList = ref<Contract[]>([]);

// 列表查询
const getList = async () => {
  const params: any = {
    pageNum: searchParm.pageNum,
    pageSize: searchParm.pageSize,
    total: searchParm.total,
  };
  if (searchParm.contractNo) params.contractNo = searchParm.contractNo;
  if (searchParm.clientName) params.clientName = searchParm.clientName;
  if (searchParm.lawyerId != null) params.lawyerId = searchParm.lawyerId;
  if (searchParm.contractType !== "") params.contractType = searchParm.contractType;
  if (searchParm.billingType !== "" && searchParm.billingType != null) params.billingType = searchParm.billingType;
  if (searchParm.status !== "" && searchParm.status != null) params.status = searchParm.status;
  if (dateRange.value && dateRange.value.length == 2) {
    params.startDate = dateRange.value[0];
    params.endDate = dateRange.value[1];
  }
  try {
    const res = await getContractListApi(params);
    if (res && res.code == 200) {
      tableList.value = res.data.records;
      searchParm.total = res.data.total;
    }
  } catch (e) {}
};
const searchBtn = () => {
  searchParm.pageNum = 1;
  getList();
};
const resetBtn = () => {
  searchParm.contractNo = "";
  searchParm.clientName = "";
  searchParm.lawyerId = undefined;
  searchParm.contractType = "";
  searchParm.billingType = "";
  searchParm.status = "";
  dateRange.value = null;
  searchBtn();
};
// 分页事件
const sizeChange = (size: number) => {
  searchParm.pageSize = size;
  getList();
};
const currentChange = (page: number) => {
  searchParm.pageNum = page;
  getList();
};

// ================= 详情 =================
const detailDialog = useDialog();
const detailData = ref<ContractDetail>({ contract: {}, changeList: [] });
const detailBtn = async (row: Contract) => {
  try {
    const res = await getContractDetailApi(row.id!);
    if (res && res.code == 200) {
      detailData.value = res.data;
      // 详情接口不返回律师姓名，用列表行数据回填
      detailData.value.contract = {
        ...(detailData.value.contract || {}),
        lawyerName: row.lawyerName,
      };
      detailDialog.dialog.title = "合同详情";
      detailDialog.dialog.width = 900;
      detailDialog.dialog.height = 680;
      detailDialog.onShow();
    }
  } catch (e) {}
};

// ================= 删除 =================
const deleteBtn = async (row: Contract) => {
  const confirm = await global.$myconfirm(`确定删除合同【${row.contractNo}】吗？`);
  if (!confirm) return;
  try {
    const res = await deleteContractApi(row.id!);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      getList();
    }
  } catch (e) {}
};

onMounted(() => {
  getList();
  nextTick(() => {
    tableHeight.value = window.innerHeight - 240;
  });
});
</script>

<style scoped></style>
