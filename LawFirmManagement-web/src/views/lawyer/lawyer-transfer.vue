<template>
  <el-main>
    <!-- 返回按钮 -->
    <el-page-header @back="$router.back()" content="律师转所记录管理"></el-page-header>
    <el-divider />

    <!-- 操作栏 -->
    <el-form :inline="true" size="default">
      <el-form-item>
        <el-input
          placeholder="请输入律师姓名"
          v-model="searchParm.name"
        ></el-input>
      </el-form-item>
      <el-form-item>
        <el-input
          placeholder="请输入身份证号"
          v-model="searchParm.idCard"
        ></el-input>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="searchBtn">搜索</el-button>
        <el-button icon="Close" @click="resetBtn" type="danger" plain>重置</el-button>
      </el-form-item>
      <el-form-item>
        <el-button v-if="global.$hasPerm(['sys:lawyer:transfer:add'])" icon="Plus" type="primary" @click="addBtn">新增转所记录</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column prop="lawyerName" label="律师姓名" align="center"></el-table-column>
      <el-table-column prop="transferType" label="转所类型" align="center">
        <template #default="scope">
          {{ scope.row.transferType === 1 ? '转入' : scope.row.transferType === 2 ? '转出' : '其他' }}
        </template>
      </el-table-column>
      <el-table-column prop="oldOrg" label="原律所" align="center"></el-table-column>
      <el-table-column prop="newOrg" label="目标律所" align="center"></el-table-column>
      <el-table-column prop="transferDate" label="转所日期" align="center"></el-table-column>
      <el-table-column prop="status" label="状态" align="center">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 0" type="warning">待审批</el-tag>
          <el-tag v-if="scope.row.status === 1" type="success">已审批</el-tag>
          <el-tag v-if="scope.row.status === 2" type="danger">驳回</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" align="center"></el-table-column>
      <el-table-column label="申请表" align="center" width="100">
        <template #default="scope">
          <el-link
            v-if="scope.row.approvalFileUrl"
            type="primary"
            :href="getFileUrl(scope.row.approvalFileUrl)"
            target="_blank"
          >查看</el-link>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column v-if="global.$hasPerm(['sys:lawyer:transfer:edit','sys:lawyer:transfer:delete','sys:lawyer:transfer:audit'])" align="center" width="420" label="操作">
        <template #default="scope">
          <el-button
            v-if="global.$hasPerm(['sys:lawyer:transfer:edit'])"
            type="primary"
            icon="Edit"
            size="default"
            @click="editBtn(scope.row)"
          >编辑</el-button>

          <el-button
            v-if="global.$hasPerm(['sys:lawyer:transfer:audit']) && scope.row.status === 0"
            type="success"
            icon="Check"
            size="default"
            @click="auditBtn(scope.row)"
          >审批通过</el-button>

          <el-button
            v-if="global.$hasPerm(['sys:lawyer:transfer:delete'])"
            type="danger"
            icon="Delete"
            size="default"
            @click="deleteBtn(scope.row.id)"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增编辑弹窗 -->
    <SysDialog
      :title="dialog.title"
      :width="dialog.width"
      :height="dialog.height"
      :visible="dialog.visible"
      @on-close="onClose"
      @on-confirm="commit"
    >
      <template v-slot:content>
        <el-form
          :model="addModel"
          ref="addForm"
          :rules="rules"
          label-width="100px"
          :inline="false"
          size="default"
        >
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item prop="transferType" label="转所类型">
                <el-select v-model="addModel.transferType" style="width:100%">
                  <el-option label="转入" :value="1"/>
                  <el-option label="转出" :value="2"/>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="transferDate" label="转所日期">
                <el-date-picker v-model="addModel.transferDate" type="date" placeholder="选择日期" style="width:100%"/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="原律所名称">
                <el-input v-model="addModel.oldOrg"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="目标律所名称">
                <el-input v-model="addModel.newOrg"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="24">
              <el-form-item label="转所申请表">
                <el-upload
                  action="#"
                  :auto-upload="false"
                  :limit="1"
                  :on-change="fileChange"
                  :on-remove="fileRemove"
                  :on-exceed="fileExceed"
                  :file-list="applyFileList"
                  ref="uploadRef"
                >
                  <el-button type="primary" icon="Upload">上传申请表</el-button>
                  <template #tip>
                    <div class="el-upload__tip">支持图片/PDF/Word等文件，大小不超过10MB</div>
                  </template>
                </el-upload>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="24">
              <el-form-item label="备注">
                <el-input v-model="addModel.remark" type="textarea" rows="3"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from "vue";
import { useRoute } from "vue-router";
import SysDialog from "@/components/SysDialog.vue";
import useDialog from "@/hooks/useDialog";
import { ElMessage, type FormInstance, type UploadFile, type UploadFiles, type UploadUserFile} from "element-plus";
import useInstance from "@/hooks/useInstance";
import {
  addTransferApi,
  editTransferApi,
  delTransferApi,
  getTransferListApi,
  confirmTransferApi
} from "@/api/lawyer/lawyerApi.ts";
import { type TransferRecord } from "@/api/lawyer/lawyer.ts";
import { uploadImageApi } from "@/api/img/index.ts";

const route = useRoute()
const { global } = useInstance()
// 当前律师ID（从路由参数获取）
const lawyerId = ref<string>(route.query.lawyerId as string)

//表单ref属性
const addForm = ref<FormInstance>();
//弹框属性
const { dialog, onClose, onShow } = useDialog();

//搜索栏绑定对象
const searchParm = reactive({
  name: "",
  idCard: "",
  currentPage: 1,
  pageSize: 10,
  total: 0,
});

//搜索按钮点击事件
const searchBtn = () => {
  getList();
}
//重置按钮点击事件
const resetBtn = () => {
  searchParm.name = '';
  searchParm.idCard = '';
  getList();
}
//新增绑定对象
const addModel = reactive<TransferRecord>({
  id: '',
  lawyerId: lawyerId.value,
  lawyerName: '',
  transferType: '',
  oldOrg: "",
  newOrg: "",
  transferDate: "",
  approvalFileUrl: "",
  status: '',
  remark: ""
});

//表单验证规则
const rules = reactive({
  transferType: [
    { required: true, trigger: ["blur", "change"], message: "请选择转所类型" },
  ]
});

// ============ 申请表上传 ============
const uploadRef = ref();
//上传组件回显列表
const applyFileList = ref<Array<UploadUserFile>>([]);

//选择文件：校验大小并上传，成功后地址存入 approvalFileUrl
const fileChange = async (uploadFile: UploadFile) => {
  const raw = uploadFile.raw;
  if (!raw) return;
  if (raw.size / 1024 / 1024 > 10) {
    ElMessage.error("文件大小不能超过10MB");
    uploadRef.value?.clearFiles();
    return;
  }
  const formData = new FormData();
  formData.append("file", raw);
  const res = await uploadImageApi(formData);
  if (res && res.code == 200 && res.data) {
    addModel.approvalFileUrl = res.data;
    ElMessage.success("申请表上传成功");
  } else {
    uploadRef.value?.clearFiles();
  }
};

//移除已上传的申请表
const fileRemove = () => {
  addModel.approvalFileUrl = "";
};

//超出数量限制
const fileExceed = (files: File[], uploadFiles: UploadFiles) => {
  ElMessage.warning("只能上传一个申请表，请先移除已选文件");
};

//列表查看申请表：拼完整地址（已含http的完整url直接返回）
const getFileUrl = (url: string) => {
  if (!url) return "";
  if (url.indexOf("http") == 0) return url;
  return process.env.BASE_API + url;
};

//区分新增/编辑标记
const tags = ref('')

//新增按钮
const addBtn = () => {
  tags.value = '0'
  dialog.title = "新增转所记录";
  dialog.width = 720
  dialog.height = 460;
  addModel.id = '';
  addModel.lawyerId = lawyerId.value
  addModel.status = ''
  //清空申请表
  addModel.approvalFileUrl = '';
  applyFileList.value = [];
  onShow();
  nextTick(() => {
    addForm.value?.resetFields();
    uploadRef.value?.clearFiles();
  })
};

//编辑
const editBtn = async (row: TransferRecord) => {
  tags.value = '1'
  dialog.title = "编辑转所记录";
  dialog.width = 720
  dialog.height = 460;
  onShow();
  nextTick(() => {
    Object.assign(addModel, row);
    //申请表回显：取地址最后一段作为文件名
    applyFileList.value = [];
    if (addModel.approvalFileUrl) {
      let name = addModel.approvalFileUrl.split("/").pop() || "申请表";
      applyFileList.value = [{ name: name, url: addModel.approvalFileUrl }];
    }
  });
};

//审批通过
const auditBtn = async (row: TransferRecord) => {
  const confirm = await global.$myconfirm(`确定审批通过【${row.oldOrg}→${row.newOrg}】这条转所记录吗？`)
  if (confirm) {
    const res = await confirmTransferApi(row.id)
    if (res && res.code == 200) {
      ElMessage.success(res.msg)
      await getList()
    }
  }
}

//删除
const deleteBtn = async (id: string) => {
  const confirm = await global.$myconfirm('确定删除该转所记录吗?')
  if (confirm) {
    let res = await delTransferApi(id)
    if (res && res.code == 200) {
      ElMessage.success(res.msg)
      await getList()
    }
  }
};

//提交表单
const commit = () => {
  addForm.value?.validate(async (valid) => {
    if (valid) {
      let res = null;
      if (tags.value == '0') {
        res = await addTransferApi(addModel);
      } else {
        res = await editTransferApi(addModel)
      }
      if (res && res.code == 200) {
        ElMessage.success(res.msg);
        await getList()
        onClose();
      }
    }
  });
};

//表格数据
const tableList = ref<TransferRecord[]>([]);
//查询表格数据
const getList = async () => {
  // 优先按搜索条件查询（姓名或身份证号）
  const params: Record<string, string> = {};
  if (searchParm.name.trim()) params.name = searchParm.name.trim();
  if (searchParm.idCard.trim()) params.idCard = searchParm.idCard.trim();
  if (Object.keys(params).length > 0) {
    let res = await getTransferListApi(params);
    if (res && res.code == 200) {
      tableList.value = res.data;
    }
    return;
  }
  // 无搜索条件时，按路由参数查单个律师的转所记录
  if (lawyerId.value == null) {
    ElMessage.error("请选择律师档案 或 请输入姓名或身份证号搜索");
    return
  }
  let res = await getTransferListApi({ lawyerId: lawyerId.value });
  if (res && res.code == 200) {
    tableList.value = res.data;
  }
};

//表格高度
const tableHeight = ref(0);

onMounted(() => {
  getList();
  nextTick(() => {
    tableHeight.value = window.innerHeight - 220;
  });
});
</script>

<style scoped></style>
