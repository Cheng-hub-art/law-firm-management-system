<template>
  <el-main>
    <!-- 搜索栏 -->
    <el-form :model="searchParm" :inline="true" size="default">
      <el-form-item>
        <el-select v-model="searchParm.status" placeholder="状态" clearable style="width: 120px">
          <el-option v-for="item in statusDict" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-input v-model="searchParm.name" placeholder="请输入姓名" clearable @keyup.enter="searchBtn"></el-input>
      </el-form-item>
      <el-form-item>
        <el-input v-model="searchParm.idCard" placeholder="请输入身份证号" clearable @keyup.enter="searchBtn"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="searchBtn">搜索</el-button>
        <el-button icon="Close" @click="resetBtn" type="danger" plain>重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column prop="name" label="姓名" align="center" width="100"></el-table-column>
      <el-table-column prop="gender" label="性别" align="center" width="70">
        <template #default="scope">{{ scope.row.gender == 1 ? '男' : '女' }}</template>
      </el-table-column>
      <el-table-column prop="idCard" label="身份证号" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column prop="phone" label="手机号码" align="center" width="140"></el-table-column>
      <el-table-column prop="status" label="状态" align="center" width="100">
        <template #default="scope">
          <el-tag :type="statusTagType(scope.row.status)" effect="dark">{{ statusName(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" width="220" label="操作">
        <template #default="scope">
          <el-button
            v-if="global.$hasPerm(['sys:onboarding:audit']) && scope.row.status == 1"
            type="success"
            icon="Check"
            size="default"
            @click="openAudit(scope.row)"
          >审核</el-button>
          <el-button
            type="info"
            icon="View"
            size="default"
            @click="openDetail(scope.row)"
          >详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      @size-change="sizeChange"
      @current-change="currentChange"
      :current-page.sync="searchParm.pageNum"
      :page-sizes="[10, 20, 40, 80, 100]"
      :page-size="searchParm.pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="searchParm.total"
      background
    >
    </el-pagination>

    <!-- 审核/详情弹窗 -->
    <SysDialog
      :title="dialog.title"
      :width="dialog.width"
      :height="dialog.height"
      :visible="dialog.visible"
      @on-close="onClose"
      @on-confirm="submitAudit"
    >
      <template #content>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="姓名">{{ detailData.application?.name }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ detailData.application?.gender == 1 ? '男' : '女' }}</el-descriptions-item>
          <el-descriptions-item label="身份证号">{{ detailData.application?.idCard }}</el-descriptions-item>
          <el-descriptions-item label="手机号码">{{ detailData.application?.phone }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ detailData.application?.email }}</el-descriptions-item>
          <el-descriptions-item label="学历">{{ detailData.application?.education }}</el-descriptions-item>
          <el-descriptions-item label="执业证号">{{ detailData.application?.practiceCertNo }}</el-descriptions-item>
          <el-descriptions-item label="律师类型">{{ detailData.application?.lawyerType == 1 ? '专职律师' : '兼职律师' }}</el-descriptions-item>
          <el-descriptions-item label="入职时间">{{ detailData.application?.hireDate }}</el-descriptions-item>
          <el-descriptions-item label="业务特长" :span="3">{{ detailData.application?.businessSpecialty }}</el-descriptions-item>
          <el-descriptions-item label="驳回原因" :span="3" v-if="detailData.application?.auditComment">{{ detailData.application?.auditComment }}</el-descriptions-item>
        </el-descriptions>
        <el-divider content-position="left">材料列表</el-divider>
        <el-table :data="detailData.materialList" border stripe max-height="240">
          <el-table-column prop="materialType" label="材料类型" align="center" width="150">
            <template #default="scope">{{ materialName(scope.row.materialType) }}</template>
          </el-table-column>
          <el-table-column prop="fileUrl" label="附件" align="center">
            <template #default="scope">
              <el-link v-if="scope.row.fileUrl" type="primary" :href="getFileUrl(scope.row.fileUrl)" target="_blank">查看</el-link>
            </template>
          </el-table-column>
          <el-table-column prop="certGetDate" label="取得日期" align="center" width="130"></el-table-column>
          <el-table-column prop="remark" label="备注" align="center"></el-table-column>
        </el-table>
        <!-- 审核操作区（仅审核模式显示） -->
        <template v-if="isAudit">
          <el-divider content-position="left">审核操作</el-divider>
          <el-form :model="auditForm" label-width="100px" size="default">
            <el-form-item label="审核结果">
              <el-radio-group v-model="auditForm.auditResult">
                <el-radio :label="1">通过（自动转档生成律师档案）</el-radio>
                <el-radio :label="2">驳回</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="驳回原因" v-if="auditForm.auditResult == 2" required>
              <el-input v-model="auditForm.auditComment" type="textarea" rows="2" placeholder="驳回时必填原因"></el-input>
            </el-form-item>
          </el-form>
        </template>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from "vue";
import SysDialog from "@/components/SysDialog.vue";
import useDialog from "@/hooks/useDialog";
import useInstance from "@/hooks/useInstance";
import { ElMessage } from "element-plus";
import { getAuditListApi, getAuditDetailApi, auditApi } from "@/api/onboarding/index.ts";
import { type OnboardingListParm, type OnboardingApplication, type OnboardingMaterial } from "@/api/onboarding/OnboardingModel.ts";

const { global } = useInstance();
// 弹框属性
const { dialog, onClose, onShow } = useDialog();

// 状态字典
const statusDict = [
  { value: 0, label: "草稿" },
  { value: 1, label: "待审核" },
  { value: 2, label: "已通过" },
  { value: 3, label: "已驳回" },
];
// 材料类型字典
const materialDict = [
  { value: 1, label: "身份证" },
  { value: 2, label: "毕业证" },
  { value: 3, label: "学位证" },
  { value: 4, label: "法律职业资格证" },
  { value: 5, label: "律师执业证" },
  { value: 6, label: "离职证明" },
  { value: 7, label: "无犯罪记录证明" },
  { value: 8, label: "体检报告" },
  { value: 9, label: "其他" },
];
// 状态值转名称
const statusName = (status?: number) => {
  const item = statusDict.find((x) => x.value == status);
  return item ? item.label : "-";
};
// 状态对应的标签颜色
const statusTagType = (status?: number) => {
  if (status == 0) return "info";
  if (status == 1) return "warning";
  if (status == 2) return "success";
  if (status == 3) return "danger";
  return "info";
};
// 材料类型值转名称
const materialName = (type: number) => {
  const item = materialDict.find((x) => x.value == type);
  return item ? item.label : "其他";
};
// 拼接完整文件地址
const getFileUrl = (url: string) => {
  if (!url) return "";
  if (url.indexOf("http") == 0) return url;
  return process.env.BASE_API + url;
};

// 搜索栏绑定对象
const searchParm = reactive({
  status: "" as number | string,
  name: "",
  idCard: "",
  pageNum: 1,
  pageSize: 10,
  total: 0,
});

// 详情数据
const detailData = reactive<{ application: OnboardingApplication; materialList: OnboardingMaterial[] }>({
  application: {} as any,
  materialList: [],
});
// 是否为审核模式（true显示审核操作区，false纯查看）
const isAudit = ref(false);
// 审核表单
const auditForm = reactive({
  auditResult: 1,
  auditComment: "",
});

// 打开审核弹窗
const openAudit = async (row: OnboardingApplication) => {
  isAudit.value = true;
  dialog.title = `入所申请审核【${row.name}】`;
  dialog.width = 1000;
  dialog.height = 720;
  auditForm.auditResult = 1;
  auditForm.auditComment = "";
  onShow();
  await loadDetail(row.id!);
};

// 打开详情弹窗（只读）
const openDetail = async (row: OnboardingApplication) => {
  isAudit.value = false;
  dialog.title = "入所申请详情";
  dialog.width = 1000;
  dialog.height = 720;
  onShow();
  await loadDetail(row.id!);
};

// 加载详情
const loadDetail = async (id: string) => {
  const res = await getAuditDetailApi(id);
  if (res && res.code == 200) {
    detailData.application = res.data.application;
    detailData.materialList = res.data.materialList || [];
  }
};

// 提交审核
const submitAudit = async () => {
  // 只读模式直接关闭
  if (!isAudit.value) {
    onClose();
    return;
  }
  if (auditForm.auditResult == 2 && !auditForm.auditComment.trim()) {
    ElMessage.warning("驳回时必须填写驳回原因");
    return;
  }
  const confirm = await global.$myconfirm(
    auditForm.auditResult == 1 ? "确定审核通过吗？通过后自动转档生成律师档案" : "确定驳回该申请吗？"
  );
  if (!confirm) return;
  const res = await auditApi(detailData.application.id!, {
    auditResult: auditForm.auditResult,
    auditComment: auditForm.auditComment,
  });
  if (res && res.code == 200) {
    ElMessage.success(res.msg);
    onClose();
    await getList();
  }
};

// 表格数据
const tableList = ref<OnboardingApplication[]>([]);
// 查询表格数据
const getList = async () => {
  const params: OnboardingListParm = {
    pageNum: searchParm.pageNum,
    pageSize: searchParm.pageSize,
  };
  if (searchParm.status !== "") params.status = searchParm.status;
  if (searchParm.name) params.name = searchParm.name;
  if (searchParm.idCard) params.idCard = searchParm.idCard;
  const res = await getAuditListApi(params);
  if (res && res.code == 200) {
    tableList.value = res.data.records || [];
    searchParm.total = res.data.total || 0;
  }
};
// 页容量改变时触发
const sizeChange = (size: number) => {
  searchParm.pageSize = size;
  getList();
};
// 页数改变时触发
const currentChange = (page: number) => {
  searchParm.pageNum = page;
  getList();
};
// 搜索按钮点击事件
const searchBtn = () => {
  searchParm.pageNum = 1;
  getList();
};
// 重置按钮点击事件
const resetBtn = () => {
  searchParm.status = "";
  searchParm.name = "";
  searchParm.idCard = "";
  searchParm.pageNum = 1;
  getList();
};
// 表格高度
const tableHeight = ref(0);
onMounted(() => {
  getList();
  nextTick(() => {
    tableHeight.value = window.innerHeight - 240;
  });
});
</script>

<style scoped></style>
