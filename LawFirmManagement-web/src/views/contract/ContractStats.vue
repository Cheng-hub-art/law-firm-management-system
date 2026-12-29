<template>
  <el-main>
    <!-- 顶部工具栏：时间段 + 发票录入 -->
    <el-form :inline="true" size="default">
      <el-form-item>
        <el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD" start-placeholder="开始日期" end-placeholder="结束日期" style="width: 240px"></el-date-picker>
      </el-form-item>
      <el-form-item>
        <el-button v-if="global.$hasPerm(['sys:contract:invoice'])" icon="Plus" type="primary" @click="invoiceBtn">发票录入</el-button>
      </el-form-item>
    </el-form>

    <el-tabs v-model="activeTab">
      <!-- 管理费-按案件类型 -->
      <el-tab-pane label="管理费·按案件类型" name="type">
        <el-button icon="Search" @click="queryFeeByType">查询</el-button>
        <el-table :data="feeByTypeList" border stripe style="margin-top: 10px">
          <el-table-column prop="month" label="月份" align="center" width="120" />
          <el-table-column prop="contractType" label="案件类型" align="center">
            <template #default="scope">{{ contractTypeName(scope.row.contractType) }}</template>
          </el-table-column>
          <el-table-column prop="amount" label="管理费" align="center" width="150" />
          <el-table-column prop="caseCount" label="案件数" align="center" width="120" />
        </el-table>
      </el-tab-pane>

      <!-- 管理费-按律师 -->
      <el-tab-pane label="管理费·按律师" name="lawyer">
        <el-button icon="Search" @click="queryFeeByLawyer">查询</el-button>
        <el-table :data="feeByLawyerList" border stripe style="margin-top: 10px">
          <el-table-column prop="lawyerName" label="律师" align="center" />
          <el-table-column prop="month" label="月份" align="center" width="120" />
          <el-table-column prop="amount" label="管理费" align="center" width="150" />
          <el-table-column prop="caseCount" label="案件数" align="center" width="120" />
        </el-table>
      </el-tab-pane>

      <!-- 收案汇总 -->
      <el-tab-pane label="收案汇总" name="summary">
        <el-form :inline="true" size="default">
          <el-form-item>
            <el-select v-model="summaryParm.billingType" placeholder="收费方式(全部)" clearable style="width: 160px">
              <el-option label="开发票" :value="1" />
              <el-option label="开收据" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-select v-model="summaryParm.contractType" placeholder="案件类型(全部)" clearable style="width: 160px">
              <el-option v-for="item in contractTypeDict" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button icon="Search" @click="querySummary">查询</el-button>
          </el-form-item>
        </el-form>
        <el-table :data="summaryList" border stripe>
          <el-table-column prop="month" label="月份" align="center" width="120" />
          <el-table-column prop="contractType" label="案件类型" align="center">
            <template #default="scope">{{ contractTypeName(scope.row.contractType) }}</template>
          </el-table-column>
          <el-table-column prop="caseCount" label="案件数" align="center" width="120" />
          <el-table-column prop="amount" label="金额" align="center" width="150" />
        </el-table>
      </el-tab-pane>

      <!-- 发票明细 -->
      <el-tab-pane label="发票明细" name="invoice">
        <el-form :inline="true" size="default">
          <el-form-item>
            <el-date-picker v-model="invoiceYear" type="year" value-format="YYYY" placeholder="选择年份" style="width: 130px"></el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-date-picker v-model="invoiceMonth" type="month" value-format="YYYY-MM" placeholder="选择月份" style="width: 140px"></el-date-picker>
          </el-form-item>
          <el-form-item>
            <LawyerSelect v-model="invoiceLawyerId" width="180px"></LawyerSelect>
          </el-form-item>
          <el-form-item>
            <el-button icon="Search" @click="queryInvoiceDetail">查询</el-button>
            <el-button icon="Close" @click="resetInvoiceFilter" type="danger" plain>重置</el-button>
          </el-form-item>
        </el-form>
        <el-table :data="invoiceDetailList" border stripe>
          <el-table-column prop="month" label="月份" align="center" width="140">
            <template #default="scope">{{ scope.row.month || '—' }}</template>
          </el-table-column>
          <el-table-column prop="lawyerName" label="律师" align="center">
            <template #default="scope">
              <span v-if="scope.row.lawyerId == null" style="font-weight: bold; color: #e6a23c">全所合计</span>
              <span v-else>
                {{ scope.row.lawyerName }}
                <span v-if="scope.row.month == null" style="color: #909399">（年度累计）</span>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="invoiceAmount" label="开票金额" align="center" width="150" />
        </el-table>
      </el-tab-pane>

      <!-- 律师个人归集 -->
      <el-tab-pane label="律师个人归集" name="collect">
        <el-form :inline="true" size="default">
          <el-form-item>
            <LawyerSelect v-model="collectParm.lawyerId" width="180px"></LawyerSelect>
          </el-form-item>
          <el-form-item>
            <el-button icon="Search" @click="queryCollect">查询</el-button>
          </el-form-item>
        </el-form>
        <el-table :data="collectList" border stripe>
          <el-table-column prop="lawyerName" label="律师" align="center" />
          <el-table-column prop="contractType" label="案件类型" align="center">
            <template #default="scope">{{ contractTypeName(scope.row.contractType) }}</template>
          </el-table-column>
          <el-table-column prop="caseCount" label="案件数" align="center" width="120" />
          <el-table-column prop="amount" label="金额" align="center" width="150" />
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 发票月度录入弹窗 -->
    <SysDialog :title="invoiceDialog.dialog.title" :width="invoiceDialog.dialog.width" :height="invoiceDialog.dialog.height" :visible="invoiceDialog.dialog.visible" @on-close="invoiceDialog.onClose" @on-confirm="invoiceCommit">
      <template #content>
        <div style="margin-bottom: 12px; color: #909399; font-size: 13px">同一律师同一个月重复录入时，会覆盖更新该月的开票金额。</div>
        <el-form :model="invoiceForm" ref="invoiceFormRef" :rules="invoiceRules" label-width="90px" size="default">
          <el-form-item prop="lawyerId" label="律师">
            <LawyerSelect v-model="invoiceForm.lawyerId"></LawyerSelect>
          </el-form-item>
          <el-form-item prop="billMonth" label="月份">
            <el-date-picker v-model="invoiceForm.billMonth" type="month" value-format="YYYY-MM" placeholder="选择月份" style="width: 100%"></el-date-picker>
          </el-form-item>
          <el-form-item prop="invoiceAmount" label="开票金额">
            <el-input-number v-model="invoiceForm.invoiceAmount" :min="0" :precision="2" :controls="false" style="width: 100%"></el-input-number>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="invoiceForm.remark" type="textarea" rows="2"></el-input>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { ElMessage, type FormInstance } from "element-plus";
import SysDialog from "@/components/SysDialog.vue";
import LawyerSelect from "@/components/LawyerSelect.vue";
import useDialog from "@/hooks/useDialog";
import useInstance from "@/hooks/useInstance";
import {
  caseSummaryApi,
  collectStatsApi,
  invoiceDetailApi,
  manageFeeByLawyerApi,
  manageFeeByTypeApi,
  saveInvoiceRecordApi,
} from "@/api/contract/index.ts";
import type { InvoiceDetailRow, StatsRow } from "@/api/contract/ContractModel.ts";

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
const contractTypeName = (v: number) => contractTypeDict.find((x) => x.value == v)?.label || "";

// 当前tab
const activeTab = ref("type");

// 全局时间段
const dateRange = ref<[string, string] | null>(null);

// 拼接统计查询参数(只传有值的)
const buildParams = () => {
  const params: any = {};
  if (dateRange.value && dateRange.value.length == 2) {
    params.startDate = dateRange.value[0];
    params.endDate = dateRange.value[1];
  }
  return params;
};

// ================= 管理费·按案件类型 =================
const feeByTypeList = ref<StatsRow[]>([]);
const queryFeeByType = async () => {
  try {
    const res = await manageFeeByTypeApi(buildParams());
    if (res && res.code == 200) feeByTypeList.value = res.data || [];
  } catch (e) {}
};

// ================= 管理费·按律师 =================
const feeByLawyerList = ref<StatsRow[]>([]);
const queryFeeByLawyer = async () => {
  try {
    const res = await manageFeeByLawyerApi(buildParams());
    if (res && res.code == 200) feeByLawyerList.value = res.data || [];
  } catch (e) {}
};

// ================= 收案汇总 =================
const summaryParm = reactive({
  billingType: "" as number | "",
  contractType: "" as number | "",
});
const summaryList = ref<StatsRow[]>([]);
const querySummary = async () => {
  const params = buildParams();
  if (summaryParm.billingType !== "" && summaryParm.billingType != null) params.billingType = summaryParm.billingType;
  if (summaryParm.contractType !== "" && summaryParm.contractType != null) params.contractType = summaryParm.contractType;
  try {
    const res = await caseSummaryApi(params);
    if (res && res.code == 200) summaryList.value = res.data || [];
  } catch (e) {}
};

// ================= 发票明细 =================
const invoiceYear = ref("");
const invoiceMonth = ref("");
const invoiceLawyerId = ref<number | undefined>(undefined);
const invoiceDetailList = ref<InvoiceDetailRow[]>([]);
const queryInvoiceDetail = async () => {
  const params = buildParams();
  if (invoiceYear.value) params.year = invoiceYear.value;
  if (invoiceMonth.value) params.month = invoiceMonth.value;
  if (invoiceLawyerId.value != null) params.lawyerId = invoiceLawyerId.value;
  try {
    const res = await invoiceDetailApi(params);
    if (res && res.code == 200) {
      // 过滤掉 ROLLUP 去掉姓名列产生的重复行(律师id有值但姓名为空)
      invoiceDetailList.value = (res.data || []).filter(
        (row: InvoiceDetailRow) => !(row.lawyerId != null && row.lawyerName == null)
      );
    }
  } catch (e) {}
};
const resetInvoiceFilter = () => {
  invoiceYear.value = "";
  invoiceMonth.value = "";
  invoiceLawyerId.value = undefined;
  queryInvoiceDetail();
};

// ================= 律师个人归集 =================
const collectParm = reactive({
  lawyerId: undefined as number | undefined,
});
const collectList = ref<StatsRow[]>([]);
const queryCollect = async () => {
  const params = buildParams();
  if (collectParm.lawyerId != null) params.lawyerId = collectParm.lawyerId;
  try {
    const res = await collectStatsApi(params);
    if (res && res.code == 200) collectList.value = res.data || [];
  } catch (e) {}
};

// ================= 发票月度录入 =================
const invoiceDialog = useDialog();
const invoiceFormRef = ref<FormInstance>();
const invoiceForm = reactive({
  lawyerId: undefined as number | undefined,
  billMonth: "",
  invoiceAmount: 0,
  remark: "",
});
const invoiceRules = reactive({
  lawyerId: [{ required: true, trigger: ["change"], message: "请选择律师" }],
  billMonth: [{ required: true, trigger: ["change"], message: "请选择月份" }],
  invoiceAmount: [{ required: true, trigger: ["change"], message: "请填写开票金额" }],
});
const invoiceBtn = () => {
  invoiceForm.lawyerId = undefined;
  invoiceForm.billMonth = "";
  invoiceForm.invoiceAmount = 0;
  invoiceForm.remark = "";
  invoiceDialog.dialog.title = "发票月度录入";
  invoiceDialog.dialog.width = 560;
  invoiceDialog.dialog.height = 430;
  invoiceDialog.onShow();
};
const invoiceCommit = () => {
  invoiceFormRef.value?.validate(async (valid: boolean) => {
    if (!valid) return;
    try {
      const res = await saveInvoiceRecordApi(invoiceForm);
      if (res && res.code == 200) {
        ElMessage.success(res.msg);
        invoiceDialog.onClose();
        queryInvoiceDetail();
      }
    } catch (e) {}
  });
};

onMounted(() => {
  queryFeeByType();
  queryFeeByLawyer();
  querySummary();
  queryInvoiceDetail();
  queryCollect();
});
</script>

<style scoped></style>
