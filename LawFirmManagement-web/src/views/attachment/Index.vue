<template>
  <el-main>
    <!-- 搜索栏 -->
    <el-form :model="searchParm" :inline="true" size="default">
      <el-form-item>
        <el-input
          v-model="searchParm.fileName"
          placeholder="请输入文件名"
          clearable
          @keyup.enter="searchBtn"
        ></el-input>
      </el-form-item>
      <el-form-item>
        <el-select
          v-model="searchParm.attachmentType"
          placeholder="附件类型"
          clearable
          style="width: 150px"
        >
          <el-option
            v-for="item in typeDict"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="searchBtn">搜索</el-button>
        <el-button icon="Close" @click="resetBtn" type="danger" plain>重置</el-button>
        <el-button
          v-if="global.$hasPerm(['sys:attachment:upload'])"
          icon="Upload"
          type="primary"
          @click="addBtn"
        >上传附件</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column prop="fileName" label="文件名" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column prop="attachmentType" label="附件类型" align="center" width="120">
        <template #default="scope">
          <el-tag type="primary" effect="dark">{{ typeName(scope.row.attachmentType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="fileSize" label="文件大小" align="center" width="120">
        <template #default="scope">{{ formatSize(scope.row.fileSize) }}</template>
      </el-table-column>
      <el-table-column prop="downloadCount" label="下载次数" align="center" width="100"></el-table-column>
      <el-table-column prop="remark" label="备注" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column align="center" width="220" label="操作">
        <template #default="scope">
          <el-button
            type="primary"
            icon="Download"
            size="default"
            @click="downloadBtn(scope.row)"
          >下载</el-button>
          <el-button
            v-if="global.$hasPerm(['sys:attachment:delete'])"
            type="danger"
            icon="Delete"
            size="default"
            @click="deleteBtn(scope.row.id)"
          >删除</el-button>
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

    <!-- 上传弹窗 -->
    <SysDialog
      :title="dialog.title"
      :width="dialog.width"
      :height="dialog.height"
      :visible="dialog.visible"
      @on-close="onClose"
      @on-confirm="commit"
    >
      <template v-slot:content>
        <el-form :model="uploadModel" label-width="90px" size="default">
          <el-form-item label="附件文件" required>
            <el-upload
              drag
              action="#"
              :auto-upload="false"
              :limit="1"
              :on-change="fileChange"
              :on-remove="fileRemove"
              :on-exceed="fileExceed"
              ref="uploadRef"
              style="width: 100%"
            >
              <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
              <div class="el-upload__text">拖拽文件到此处 或 <em>点击上传</em></div>
              <template #tip>
                <div class="el-upload__tip">仅支持 doc/docx/xls/xlsx/pdf/txt/ppt/pptx/wps，大小不超过 50MB</div>
              </template>
            </el-upload>
          </el-form-item>
          <el-form-item label="附件类型">
            <el-select v-model="uploadModel.attachmentType" style="width: 100%">
              <el-option
                v-for="item in typeDict"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="uploadModel.remark" type="textarea" rows="2"></el-input>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from "vue";
import SysDialog from "@/components/SysDialog.vue";
import useDialog from "@/hooks/useDialog";
import useInstance from "@/hooks/useInstance";
import { ElMessage, type UploadFile, type UploadFiles } from "element-plus";
import {
  uploadAttachmentApi,
  getAttachmentListApi,
  deleteAttachmentApi,
  downloadAttachmentApi,
} from "@/api/attachment/index.ts";
import { type AttachmentListParm, type Attachment } from "@/api/attachment/AttachmentModel.ts";

const { global } = useInstance();
// 弹框属性
const { dialog, onClose, onShow } = useDialog();

// 附件类型字典
const typeDict = [
  { value: 1, label: "合同模板" },
  { value: 2, label: "解除合同" },
  { value: 3, label: "情况说明" },
  { value: 4, label: "其他" },
];
// 类型值转名称（表格标签展示）
const typeName = (type: number) => {
  const item = typeDict.find((x) => x.value == type);
  return item ? item.label : "其他";
};

// 文件大小格式化
const formatSize = (size?: number) => {
  if (!size && size !== 0) return "-";
  if (size < 1024) return size + " B";
  if (size < 1024 * 1024) return (size / 1024).toFixed(1) + " KB";
  return (size / 1024 / 1024).toFixed(1) + " MB";
};

// 搜索栏绑定对象
const searchParm = reactive({
  fileName: "",
  attachmentType: "" as number | string,
  pageNum: 1,
  pageSize: 10,
  total: 0,
});

// 上传弹窗绑定对象（attachmentType 默认4=其他）
const uploadModel = reactive({
  attachmentType: 4,
  remark: "",
});

// 待上传的文件、上传组件ref
const fileList = ref<File>();
const uploadRef = ref();

// 新增按钮：打开上传弹窗
const addBtn = () => {
  dialog.title = "上传附件";
  dialog.width = 650;
  dialog.height = 400;
  uploadModel.attachmentType = 4;
  uploadModel.remark = "";
  fileList.value = undefined;
  onShow();
  nextTick(() => {
    uploadRef.value?.clearFiles();
  });
};

// 文件选择/变更：校验格式与大小
const fileChange = (uploadFile: UploadFile) => {
  const raw = uploadFile.raw;
  if (!raw) return;
  const ext = raw.name.substring(raw.name.lastIndexOf(".") + 1).toLowerCase();
  const allowExt = ["doc", "docx", "xls", "xlsx", "pdf", "txt", "ppt", "pptx", "wps"];
  if (allowExt.indexOf(ext) == -1) {
    ElMessage.error("仅支持 doc/docx/xls/xlsx/pdf/txt/ppt/pptx/wps 格式");
    uploadRef.value?.clearFiles();
    return;
  }
  if (raw.size / 1024 / 1024 > 50) {
    ElMessage.error("文件大小不能超过 50MB");
    uploadRef.value?.clearFiles();
    return;
  }
  fileList.value = raw;
};

// 移除已选文件
const fileRemove = () => {
  fileList.value = undefined;
};

// 超出数量限制
const fileExceed = (files: File[], uploadFiles: UploadFiles) => {
  ElMessage.warning("一次只能上传一个文件，请先移除已选文件");
};

// 提交上传
const commit = async () => {
  if (!fileList.value) {
    ElMessage.warning("请选择要上传的文件");
    return;
  }
  const formData = new FormData();
  formData.append("file", fileList.value);
  formData.append("attachmentType", String(uploadModel.attachmentType));
  formData.append("remark", uploadModel.remark);
  const res = await uploadAttachmentApi(formData);
  if (res && res.code == 200) {
    ElMessage.success(res.msg || "上传成功");
    onClose();
    getList();
  }
};

// 下载：blob流下载（携带token）
const downloadBtn = async (row: Attachment) => {
  try {
    const blob = (await downloadAttachmentApi(row.id)) as any;
    // 后端返回错误时（如token失效），blob内容是JSON文本，解析后提示
    if (blob && blob.type && blob.type.includes("application/json")) {
      const text = await blob.text();
      const json = JSON.parse(text);
      ElMessage.error(json.msg || "下载失败");
      return;
    }
    // 创建临时链接触发浏览器保存
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = row.fileName;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    window.URL.revokeObjectURL(url);
    ElMessage.success("下载成功");
    getList(); // 刷新列表，下载次数+1后可看到变化
  } catch (e) {
    // 404等HTTP错误已由响应拦截器统一提示
  }
};

// 删除
const deleteBtn = async (id: string) => {
  const confirm = await global.$myconfirm("确定删除该附件吗？记录与文件将同时删除");
  if (confirm) {
    const res = await deleteAttachmentApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
    }
  }
};

// 表格数据
const tableList = ref<Attachment[]>([]);
// 查询表格数据（空条件不传参）
const getList = async () => {
  const params: AttachmentListParm = {
    pageNum: searchParm.pageNum,
    pageSize: searchParm.pageSize,
  };
  if (searchParm.fileName) params.fileName = searchParm.fileName;
  if (searchParm.attachmentType !== "") params.attachmentType = searchParm.attachmentType;
  const res = await getAttachmentListApi(params);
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
  searchParm.fileName = "";
  searchParm.attachmentType = "";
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
