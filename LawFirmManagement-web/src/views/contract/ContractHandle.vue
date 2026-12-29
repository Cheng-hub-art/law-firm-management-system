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
        <el-select v-model="searchParm.status" placeholder="合同状态" clearable style="width: 150px">
          <el-option label="待主任填写" :value="0" />
          <el-option label="履行中" :value="1" />
          <el-option label="已变更" :value="2" />
          <el-option label="已解除" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="searchBtn">搜索</el-button>
        <el-button icon="Close" @click="resetBtn" type="danger" plain>重置</el-button>
        <el-button v-if="global.$hasPerm(['sys:contract:add'])" icon="Plus" type="primary" @click="addBtn">领用登记</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column prop="contractNo" label="合同号" align="center" width="150" />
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
      <el-table-column
        v-if="global.$hasPerm(['sys:contract:director', 'sys:contract:change', 'sys:contract:terminate', 'sys:contract:return'])"
        label="操作"
        align="center"
        width="360"
      >
        <template #default="scope">
          <el-button v-if="global.$hasPerm(['sys:contract:director']) && scope.row.status == 0" type="primary" size="small" icon="Edit" @click="directorBtn(scope.row)">主任填写</el-button>
          <el-button v-if="global.$hasPerm(['sys:contract:change']) && scope.row.status != 3" type="warning" size="small" icon="Refresh" @click="changeBtn(scope.row)">变更</el-button>
          <el-button v-if="global.$hasPerm(['sys:contract:terminate']) && scope.row.status != 3" type="danger" size="small" icon="CircleClose" @click="terminateBtn(scope.row)">解除</el-button>
          <el-button v-if="global.$hasPerm(['sys:contract:return']) && scope.row.isReturned != 1" type="success" size="small" icon="Upload" @click="returnBtn(scope.row)">收回</el-button>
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

    <!-- 领用登记弹窗 -->
    <SysDialog :title="addDialog.dialog.title" :width="addDialog.dialog.width" :height="addDialog.dialog.height" :visible="addDialog.dialog.visible" @on-close="addDialog.onClose" @on-confirm="commit">
      <template #content>
        <el-form :model="addModel" ref="addFormRef" :rules="rules" label-width="100px" size="default">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item prop="contractNo" label="合同号">
                <el-input v-model="addModel.contractNo" placeholder="如 2026-甲-001"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="领用日期">
                <el-date-picker v-model="addModel.contractDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%"></el-date-picker>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item prop="lawyerId" label="经办律师">
                <LawyerSelect v-model="addModel.lawyerId"></LawyerSelect>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="contractType" label="案件类型">
                <el-select v-model="addModel.contractType" style="width: 100%">
                  <el-option v-for="item in contractTypeDict" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item prop="clientName" label="委托人">
                <el-input v-model="addModel.clientName"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="委托人电话">
                <el-input v-model="addModel.clientPhone"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="案由">
                <el-input v-model="addModel.caseCause"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="billingType" label="收费方式">
                <el-radio-group v-model="addModel.billingType">
                  <el-radio :value="1">开发票</el-radio>
                  <el-radio :value="2">开收据</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="合同金额">
                <el-input-number v-model="addModel.contractAmount" :min="0" :precision="2" :controls="false" style="width: 100%"></el-input-number>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <div v-if="addModel.billingType == 1" style="color: #e6a23c; font-size: 12px; line-height: 32px">开发票案件：管理费、收案金额固定为 0</div>
            </el-col>
          </el-row>
        </el-form>
      </template>
    </SysDialog>

    <!-- 主任填写弹窗 -->
    <SysDialog :title="directorDialog.dialog.title" :width="directorDialog.dialog.width" :height="directorDialog.dialog.height" :visible="directorDialog.dialog.visible" @on-close="directorDialog.onClose" @on-confirm="directorCommit">
      <template #content>
        <el-form :model="directorForm" ref="directorFormRef" :rules="directorRules" label-width="100px" size="default">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item prop="manageFee" label="管理费">
                <el-input-number v-model="directorForm.manageFee" :min="0" :precision="2" :controls="false" :disabled="directorRow?.billingType == 1" style="width: 100%"></el-input-number>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="caseAmount" label="收案金额">
                <el-input-number v-model="directorForm.caseAmount" :min="0" :precision="2" :controls="false" :disabled="directorRow?.billingType == 1" style="width: 100%"></el-input-number>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="缴费时间">
                <el-date-picker v-model="directorForm.payTime" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%"></el-date-picker>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="备注">
            <el-input v-model="directorForm.remark" type="textarea" rows="3"></el-input>
          </el-form-item>
          <div v-if="directorRow?.billingType == 1" style="color: #e6a23c; font-size: 12px">该合同为开发票案件，管理费、收案金额固定为 0</div>
        </el-form>
      </template>
    </SysDialog>

    <!-- 合同变更弹窗 -->
    <SysDialog :title="changeDialog.dialog.title" :width="changeDialog.dialog.width" :height="changeDialog.dialog.height" :visible="changeDialog.dialog.visible" @on-close="changeDialog.onClose" @on-confirm="changeCommit">
      <template #content>
        <el-form :model="changeForm" ref="changeFormRef" :rules="changeRules" label-width="125px" size="default">
          <el-form-item prop="changeType" label="变更类型">
            <el-radio-group v-model="changeForm.changeType">
              <el-radio :value="1">追加律师费</el-radio>
              <el-radio :value="2">退律师费</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item prop="changeAmount" label="律师费变更金额">
                <el-input-number v-model="changeForm.changeAmount" :min="0" :precision="2" :controls="false" style="width: 80%"></el-input-number>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="manageFeeChange" label="管理费变更金额">
                <el-input-number v-model="changeForm.manageFeeChange" :min="0" :precision="2" :controls="false" style="width: 80%"></el-input-number>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="情况说明">
            <el-input v-model="changeForm.situationDesc" type="textarea" rows="3"></el-input>
          </el-form-item>
          <el-form-item label="情况说明附件">
            <el-upload action="#" :auto-upload="false" :limit="1" :on-change="changeFileChange" :on-remove="changeFileRemove" :on-exceed="changeFileExceed" :file-list="changeFileList">
              <el-button type="primary" icon="Upload">上传附件</el-button>
              <template #tip>
                <div style="font-size: 12px; color: #909399">支持图片、PDF，只能上传一个文件</div>
              </template>
            </el-upload>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- 合同解除弹窗 -->
    <SysDialog :title="terminateDialog.dialog.title" :width="terminateDialog.dialog.width" :height="terminateDialog.dialog.height" :visible="terminateDialog.dialog.visible" @on-close="terminateDialog.onClose" @on-confirm="terminateCommit">
      <template #content>
        <div style="margin-bottom: 12px; color: #f56c6c; font-size: 13px">解除后：合同金额、管理费、收案金额将全部清零，状态变为"已解除"，该操作不可撤销。</div>
        <el-form label-width="100px" size="default">
          <el-form-item label="解除合同附件">
            <el-upload action="#" :auto-upload="false" :limit="1" :on-change="terminateFileChange" :on-remove="terminateFileRemove" :on-exceed="terminateFileExceed" :file-list="terminateFileList">
              <el-button type="primary" icon="Upload">上传附件</el-button>
            </el-upload>
          </el-form-item>
          <el-form-item v-if="terminateRow?.terminateFileUrl" label="当前附件">
            <el-link type="primary" :href="getFileUrl(terminateRow.terminateFileUrl)" target="_blank">查看已上传的解除合同文件</el-link>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- 合同收回弹窗 -->
    <SysDialog :title="returnDialog.dialog.title" :width="returnDialog.dialog.width" :height="returnDialog.dialog.height" :visible="returnDialog.dialog.visible" @on-close="returnDialog.onClose" @on-confirm="returnCommit">
      <template #content>
        <div style="margin-bottom: 12px; color: #909399; font-size: 13px">收回后合同标记为"已交回"，请上传收回的合同 PDF 文件。</div>
        <el-form label-width="100px" size="default">
          <el-form-item label="合同PDF">
            <el-upload action="#" :auto-upload="false" :limit="1" :on-change="returnFileChange" :on-remove="returnFileRemove" :on-exceed="returnFileExceed" :file-list="returnFileList">
              <el-button type="primary" icon="Upload">上传PDF</el-button>
            </el-upload>
          </el-form-item>
          <el-form-item v-if="returnRow?.returnPdfUrl" label="当前PDF">
            <el-link type="primary" :href="getFileUrl(returnRow.returnPdfUrl)" target="_blank">查看已收回的合同PDF</el-link>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from "vue";
import { ElMessage, type FormInstance, type UploadFile, type UploadUserFile } from "element-plus";
import SysDialog from "@/components/SysDialog.vue";
import LawyerSelect from "@/components/LawyerSelect.vue";
import useDialog from "@/hooks/useDialog";
import useInstance from "@/hooks/useInstance";
import { uploadImageApi } from "@/api/img/index.ts";
import {
  addContractApi,
  changeContractApi,
  directorFillApi,
  getContractListApi,
  returnContractApi,
  terminateContractApi,
} from "@/api/contract/index.ts";
import type { Contract } from "@/api/contract/ContractModel.ts";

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

// 状态字典
const statusName = (v: number) => ["待主任填写", "履行中", "已变更", "已解除"][v] || "";
const statusTagType = (v: number) => ["info", "success", "warning", "danger"][v] || "info";

// 日期格式化显示
const fmtDate = (d: any) => (d ? String(d).substring(0, 10) : "");

// 文件地址拼接
const getFileUrl = (url?: string) => (url ? process.env.BASE_API + url : "");

// 今天日期(默认领用日期)
const defaultDate = () => {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
};

// 表格高度
const tableHeight = ref(0);

// 搜索参数
const searchParm = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  contractNo: "",
  clientName: "",
  status: "" as number | "",
});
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
  if (searchParm.status !== "" && searchParm.status != null) params.status = searchParm.status;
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
  searchParm.status = "";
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

// ================= 领用登记 =================
const addDialog = useDialog();
const addFormRef = ref<FormInstance>();
const addModel = reactive<Contract>({
  contractNo: "",
  contractDate: "",
  lawyerId: undefined,
  clientName: "",
  clientPhone: "",
  contractType: undefined,
  caseCause: "",
  billingType: undefined,
  contractAmount: 0,
});
const rules = reactive({
  contractNo: [{ required: true, trigger: ["blur", "change"], message: "请填写合同号" }],
  lawyerId: [{ required: true, trigger: ["change"], message: "请选择经办律师" }],
  clientName: [{ required: true, trigger: ["blur", "change"], message: "请填写委托人" }],
  contractType: [{ required: true, trigger: ["change"], message: "请选择案件类型" }],
  billingType: [{ required: true, trigger: ["change"], message: "请选择收费方式" }],
});
const addBtn = () => {
  Object.keys(addModel).forEach((key) => {
    (addModel as any)[key] = "";
  });
  addModel.contractDate = defaultDate();
  addModel.contractAmount = 0;
  addModel.lawyerId = undefined;
  addModel.contractType = undefined;
  addModel.billingType = undefined;
  addDialog.dialog.title = "合同领用登记";
  addDialog.dialog.width = 760;
  addDialog.dialog.height = 460;
  addDialog.onShow();
};
const commit = () => {
  addFormRef.value?.validate(async (valid: boolean) => {
    if (!valid) return;
    try {
      const res = await addContractApi(addModel);
      if (res && res.code == 200) {
        ElMessage.success(res.msg);
        addDialog.onClose();
        getList();
      }
    } catch (e) {}
  });
};

// ================= 主任填写 =================
const directorDialog = useDialog();
const directorFormRef = ref<FormInstance>();
const directorRow = ref<Contract>();
const directorForm = reactive({ manageFee: 0, caseAmount: 0, payTime: "", remark: "" });
const directorRules = reactive({
  manageFee: [{ required: true, trigger: ["change"], message: "请填写管理费" }],
  caseAmount: [{ required: true, trigger: ["change"], message: "请填写收案金额" }],
});
const directorBtn = (row: Contract) => {
  directorRow.value = row;
  directorForm.manageFee = row.manageFee ?? 0;
  directorForm.caseAmount = row.caseAmount ?? 0;
  directorForm.payTime = row.payTime || "";
  directorForm.remark = row.remark || "";
  directorDialog.dialog.title = "主任填写";
  directorDialog.dialog.width = 650;
  directorDialog.dialog.height = 420;
  directorDialog.onShow();
};
const directorCommit = () => {
  directorFormRef.value?.validate(async (valid: boolean) => {
    if (!valid) return;
    try {
      const res = await directorFillApi(directorRow.value!.id!, directorForm);
      if (res && res.code == 200) {
        ElMessage.success(res.msg);
        directorDialog.onClose();
        getList();
      }
    } catch (e) {}
  });
};

// ================= 合同变更 =================
const changeDialog = useDialog();
const changeFormRef = ref<FormInstance>();
const changeRow = ref<Contract>();
const changeForm = reactive({
  changeType: 1,
  changeAmount: 0,
  manageFeeChange: 0,
  situationDesc: "",
  situationFileUrl: "",
});
const changeRules = reactive({
  changeType: [{ required: true, trigger: ["change"], message: "请选择变更类型" }],
  changeAmount: [{ required: true, trigger: ["change"], message: "请填写律师费变更金额" }],
  manageFeeChange: [{ required: true, trigger: ["change"], message: "请填写管理费变更金额" }],
});
const changeFileList = ref<UploadUserFile[]>([]);
const changeBtn = (row: Contract) => {
  changeRow.value = row;
  changeForm.changeType = 1;
  changeForm.changeAmount = 0;
  changeForm.manageFeeChange = 0;
  changeForm.situationDesc = "";
  changeForm.situationFileUrl = "";
  changeFileList.value = [];
  changeDialog.dialog.title = "合同变更";
  changeDialog.dialog.width = 700;
  changeDialog.dialog.height = 520;
  changeDialog.onShow();
};
const changeCommit = () => {
  changeFormRef.value?.validate(async (valid: boolean) => {
    if (!valid) return;
    try {
      const res = await changeContractApi(changeRow.value!.id!, changeForm);
      if (res && res.code == 200) {
        ElMessage.success(res.msg);
        changeDialog.onClose();
        getList();
      }
    } catch (e) {}
  });
};

// ================= 合同解除 =================
const terminateDialog = useDialog();
const terminateRow = ref<Contract>();
const terminateFileUrl = ref("");
const terminateFileList = ref<UploadUserFile[]>([]);
const terminateBtn = (row: Contract) => {
  terminateRow.value = row;
  terminateFileUrl.value = "";
  terminateFileList.value = [];
  terminateDialog.dialog.title = "合同解除";
  terminateDialog.dialog.width = 600;
  terminateDialog.dialog.height = 360;
  terminateDialog.onShow();
};
const terminateCommit = async () => {
  const confirm = await global.$myconfirm("解除后合同金额、管理费、收案金额将全部清零，状态变为已解除，确定解除该合同吗？");
  if (!confirm) return;
  try {
    const res = await terminateContractApi(terminateRow.value!.id!, terminateFileUrl.value);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      terminateDialog.onClose();
      getList();
    }
  } catch (e) {}
};

// ================= 合同收回 =================
const returnDialog = useDialog();
const returnRow = ref<Contract>();
const returnFileUrl = ref("");
const returnFileList = ref<UploadUserFile[]>([]);
const returnBtn = (row: Contract) => {
  returnRow.value = row;
  returnFileUrl.value = "";
  returnFileList.value = [];
  returnDialog.dialog.title = "合同收回";
  returnDialog.dialog.width = 600;
  returnDialog.dialog.height = 360;
  returnDialog.onShow();
};
const returnCommit = async () => {
  try {
    const res = await returnContractApi(returnRow.value!.id!, returnFileUrl.value);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      returnDialog.onClose();
      getList();
    }
  } catch (e) {}
};

// ================= 文件上传公共处理 =================
// 上传单个文件到服务器，返回图片/PDF相对地址
const uploadSingle = async (uploadFile: UploadFile): Promise<string> => {
  if (!uploadFile.raw) return "";
  const formData = new FormData();
  formData.append("file", uploadFile.raw);
  try {
    const res = await uploadImageApi(formData);
    if (res && res.code == 200) {
      ElMessage.success("上传成功");
      return res.data;
    }
  } catch (e) {}
  return "";
};
const fileExceed = () => ElMessage.warning("只能上传一个文件，请先移除已选文件");

// 变更附件
const changeFileChange = async (uploadFile: UploadFile) => {
  const url = await uploadSingle(uploadFile);
  if (url) changeForm.situationFileUrl = url;
};
const changeFileRemove = () => {
  changeForm.situationFileUrl = "";
};
const changeFileExceed = () => fileExceed();

// 解除附件
const terminateFileChange = async (uploadFile: UploadFile) => {
  const url = await uploadSingle(uploadFile);
  if (url) terminateFileUrl.value = url;
};
const terminateFileRemove = () => {
  terminateFileUrl.value = "";
};
const terminateFileExceed = () => fileExceed();

// 收回PDF
const returnFileChange = async (uploadFile: UploadFile) => {
  const url = await uploadSingle(uploadFile);
  if (url) returnFileUrl.value = url;
};
const returnFileRemove = () => {
  returnFileUrl.value = "";
};
const returnFileExceed = () => fileExceed();

onMounted(() => {
  getList();
  nextTick(() => {
    tableHeight.value = window.innerHeight - 240;
  });
});
</script>

<style scoped></style>
