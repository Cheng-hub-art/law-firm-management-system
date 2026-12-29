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
        <el-button v-if="global.$hasPerm(['sys:onboarding:add'])" icon="Plus" type="primary" @click="addBtn">新增申请</el-button>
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
      <el-table-column align="center" width="420" label="操作">
        <template #default="scope">
          <el-button
            v-if="scope.row.status == 0 || scope.row.status == 3"
            type="primary" icon="Edit" size="default"
            @click="editBtn(scope.row)"
          >编辑</el-button>
          <el-button
            v-if="scope.row.status == 0 || scope.row.status == 3"
            type="success" icon="Files" size="default"
            @click="materialBtn(scope.row)"
          >材料管理</el-button>
          <el-button
            v-if="scope.row.status == 0 || scope.row.status == 3"
            type="warning" icon="Promotion" size="default"
            @click="submitBtn(scope.row)"
          >提交审核</el-button>
          <el-button
            type="info" icon="View" size="default"
            @click="detailBtn(scope.row)"
          >详情</el-button>
          <el-button
            v-if="scope.row.status == 2 && scope.row.lawyerId"
            type="primary" icon="Search" size="default"
            @click="goLawyer(scope.row)"
          >查看档案</el-button>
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
        <el-form :model="addModel" ref="addForm" :rules="rules" label-width="100px" size="default">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item prop="name" label="姓名">
                <el-input v-model="addModel.name"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="gender" label="性别">
                <el-radio-group v-model="addModel.gender">
                  <el-radio :label="1">男</el-radio>
                  <el-radio :label="2">女</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="出生日期">
                <el-date-picker v-model="addModel.birthDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width:100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="民族">
                <el-input v-model="addModel.nation"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="政治面貌">
                <el-input v-model="addModel.politicalStatus"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="idCard" label="身份证号">
                <el-input v-model="addModel.idCard"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item prop="phone" label="手机号码">
                <el-input v-model="addModel.phone"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="邮箱">
                <el-input v-model="addModel.email"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="24">
              <el-form-item label="住址">
                <el-input v-model="addModel.address"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="毕业院校">
                <el-input v-model="addModel.graduateSchool"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="专业">
                <el-input v-model="addModel.major"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="学历">
                <el-select v-model="addModel.education" style="width:100%">
                  <el-option label="大专" value="大专" />
                  <el-option label="本科" value="本科" />
                  <el-option label="硕士" value="硕士" />
                  <el-option label="博士" value="博士" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="执业证号">
                <el-input v-model="addModel.practiceCertNo"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="获资日期">
                <el-date-picker v-model="addModel.qualificationGetDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width:100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="律师类型">
                <el-select v-model="addModel.lawyerType" style="width:100%">
                  <el-option label="专职律师" :value="1" />
                  <el-option label="兼职律师" :value="2" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="兼职单位">
                <el-input v-model="addModel.partTimeCompany"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="入职时间">
                <el-date-picker v-model="addModel.hireDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width:100%" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="24">
              <el-form-item label="业务特长">
                <el-input v-model="addModel.businessSpecialty"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="证件照">
                <UploadImage ref="photoUploadRef" @getImg="getPhotoImg" :fileList="photoFileList" :oldUrl="photoOldUrl" :limit="1"></UploadImage>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="申请表">
                <el-upload
                  action="#"
                  :auto-upload="false"
                  :limit="1"
                  :on-change="resumeChange"
                  :on-remove="resumeRemove"
                  :on-exceed="resumeExceed"
                  :file-list="resumeFileList"
                  ref="resumeUploadRef"
                >
                  <el-button type="primary" icon="Upload">上传申请表</el-button>
                  <template #tip>
                    <div class="el-upload__tip">支持PDF等文件，大小不超过10MB</div>
                  </template>
                </el-upload>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
    </SysDialog>

    <!-- 材料管理弹窗 -->
    <SysDialog
      :title="materialDialog.dialog.title"
      :width="materialDialog.dialog.width"
      :height="materialDialog.dialog.height"
      :visible="materialDialog.dialog.visible"
      @on-close="materialDialog.onClose"
      @on-confirm="materialDialog.onClose"
    >
      <template #content>
        <el-table :data="materialList" border stripe max-height="280">
          <el-table-column prop="materialType" label="材料类型" align="center" width="140">
            <template #default="scope">{{ materialName(scope.row.materialType) }}</template>
          </el-table-column>
          <el-table-column prop="fileUrl" label="附件" align="center">
            <template #default="scope">
              <el-link v-if="scope.row.fileUrl" type="primary" :href="getFileUrl(scope.row.fileUrl)" target="_blank">查看</el-link>
            </template>
          </el-table-column>
          <el-table-column prop="certGetDate" label="取得日期" align="center" width="120"></el-table-column>
          <el-table-column prop="remark" label="备注" align="center"></el-table-column>
          <el-table-column label="操作" align="center" width="100">
            <template #default="scope">
              <el-button size="small" type="danger" @click="deleteMaterialBtn(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-divider content-position="left">新增材料</el-divider>
        <el-form :model="materialForm" :inline="true" size="default">
          <el-form-item label="材料类型">
            <el-select v-model="materialForm.materialType" style="width: 180px">
              <el-option v-for="item in materialDict" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="取得日期">
            <el-date-picker v-model="materialForm.certGetDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="materialForm.remark" placeholder="备注" style="width: 150px"></el-input>
          </el-form-item>
          <el-form-item label="附件">
            <el-upload
              action="#"
              :auto-upload="false"
              :limit="1"
              :on-change="materialFileChange"
              :on-remove="materialFileRemove"
              :on-exceed="materialFileExceed"
              :file-list="materialFileList"
              ref="materialUploadRef"
            >
              <el-button type="primary" icon="Upload">选择文件</el-button>
            </el-upload>
          </el-form-item>
          <el-form-item>
            <el-button type="success" icon="Check" @click="addMaterialBtn">添加材料</el-button>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- 详情弹窗 -->
    <SysDialog
      title="申请详情"
      :width="detailDialog.dialog.width"
      :height="detailDialog.dialog.height"
      :visible="detailDialog.dialog.visible"
      :show-cancel="false"
      :show-confirm="false"
      @on-close="detailDialog.onClose"
    >
      <template #content>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="姓名">{{ detailData.application?.name }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ detailData.application?.gender == 1 ? '男' : '女' }}</el-descriptions-item>
          <el-descriptions-item label="身份证号">{{ detailData.application?.idCard }}</el-descriptions-item>
          <el-descriptions-item label="手机号码">{{ detailData.application?.phone }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ detailData.application?.email }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusTagType(detailData.application?.status)" effect="dark">{{ statusName(detailData.application?.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="执业证号">{{ detailData.application?.practiceCertNo }}</el-descriptions-item>
          <el-descriptions-item label="律师类型">{{ detailData.application?.lawyerType == 1 ? '专职律师' : '兼职律师' }}</el-descriptions-item>
          <el-descriptions-item label="入职时间">{{ detailData.application?.hireDate }}</el-descriptions-item>
          <el-descriptions-item label="业务特长" :span="3">{{ detailData.application?.businessSpecialty }}</el-descriptions-item>
          <el-descriptions-item label="驳回原因" :span="3" v-if="detailData.application?.auditComment">{{ detailData.application?.auditComment }}</el-descriptions-item>
          <el-descriptions-item label="申请表" :span="3">
            <el-link v-if="detailData.application?.resumeUrl" type="primary" :href="getFileUrl(detailData.application?.resumeUrl)" target="_blank">查看申请表</el-link>
            <span v-else style="color:#909399">未上传</span>
          </el-descriptions-item>
        </el-descriptions>
        <el-divider content-position="left">材料列表</el-divider>
        <el-table :data="detailData.materialList" border stripe max-height="300">
          <el-table-column prop="materialType" label="材料类型" align="center" width="140">
            <template #default="scope">{{ materialName(scope.row.materialType) }}</template>
          </el-table-column>
          <el-table-column prop="fileUrl" label="附件" align="center">
            <template #default="scope">
              <el-link v-if="scope.row.fileUrl" type="primary" :href="getFileUrl(scope.row.fileUrl)" target="_blank">查看</el-link>
            </template>
          </el-table-column>
          <el-table-column prop="certGetDate" label="取得日期" align="center" width="120"></el-table-column>
          <el-table-column prop="remark" label="备注" align="center"></el-table-column>
        </el-table>
      </template>
    </SysDialog>
  </el-main>
</template>
<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import SysDialog from "@/components/SysDialog.vue";
import UploadImage from "@/components/UploadImage.vue";
import useDialog from "@/hooks/useDialog";
import useInstance from "@/hooks/useInstance";
import { ElMessage, type FormInstance, type UploadFile, type UploadFiles, type UploadUserFile } from "element-plus";
import { type NewType } from "@/type/BaseType.ts";
import { uploadImageApi } from "@/api/img/index.ts";
import {
  addApplicationApi,
  editApplicationApi,
  submitApplicationApi,
  getApplicationListApi,
  getApplicationDetailApi,
  uploadMaterialApi,
  delMaterialApi,
} from "@/api/onboarding/index.ts";
import { type OnboardingListParm, type OnboardingApplication, type OnboardingMaterial } from "@/api/onboarding/OnboardingModel.ts";

const router = useRouter();
const { global } = useInstance();
// 主弹框属性
const { dialog, onClose, onShow } = useDialog();
// 材料管理弹窗
const materialDialog = useDialog();
// 详情弹窗
const detailDialog = useDialog();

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

// 新增/编辑绑定对象
const addModel = reactive<OnboardingApplication>({
  name: "",
  gender: 1,
  birthDate: "",
  nation: "",
  politicalStatus: "",
  idCard: "",
  phone: "",
  email: "",
  address: "",
  graduateSchool: "",
  major: "",
  education: "",
  practiceCertNo: "",
  qualificationGetDate: "",
  lawyerType: 1,
  partTimeCompany: "",
  businessSpecialty: "",
  hireDate: "",
  photoUrl: "",
  resumeUrl: "",
});
// 表单ref
const addForm = ref<FormInstance>();
// 表单验证规则
const rules = reactive({
  name: [{ required: true, trigger: ["blur", "change"], message: "请输入姓名" }],
  gender: [{ required: true, trigger: ["blur", "change"], message: "请选择性别" }],
  idCard: [{ required: true, trigger: ["blur", "change"], message: "请输入身份证号" }],
  phone: [{ required: true, trigger: ["blur", "change"], message: "请输入手机号码" }],
});
// 区分新增/编辑标记
const tags = ref("0");

// ============ 照片上传 ============
const photoUploadRef = ref();
const photoFileList = ref<Array<UploadUserFile>>([]);
const photoOldUrl = ref<Array<{ url: string }>>([]);
const photoImgUrl = ref<Array<{ url: string }>>([]);
// 照片上传回调：url存入 addModel.photoUrl
const getPhotoImg = (img: NewType) => {
  photoImgUrl.value = photoOldUrl.value.concat(img.newImgUrl);
  if (img.deleteUrl.length > 0) {
    let newArr = photoImgUrl.value.filter(
      (x) => !img.deleteUrl.some((item) => x.url == item.url)
    );
    photoImgUrl.value = newArr;
  }
  let url = "";
  for (let k = 0; k < photoImgUrl.value.length; k++) {
    url = url + photoImgUrl.value[k].url + ",";
  }
  addModel.photoUrl = url.substring(0, url.lastIndexOf(","));
};

// ============ 简历上传 ============
const resumeUploadRef = ref();
const resumeFileList = ref<Array<UploadUserFile>>([]);
// 选择简历文件：上传成功后地址存入 addModel.resumeUrl
const resumeChange = async (uploadFile: UploadFile) => {
  const raw = uploadFile.raw;
  if (!raw) return;
  if (raw.size / 1024 / 1024 > 10) {
    ElMessage.error("简历大小不能超过10MB");
    resumeUploadRef.value?.clearFiles();
    return;
  }
  const formData = new FormData();
  formData.append("file", raw);
  const res = await uploadImageApi(formData);
  if (res && res.code == 200 && res.data) {
    addModel.resumeUrl = res.data;
    ElMessage.success("简历上传成功");
  } else {
    resumeUploadRef.value?.clearFiles();
  }
};
// 移除简历
const resumeRemove = () => {
  addModel.resumeUrl = "";
};
// 超出数量限制
const resumeExceed = (files: File[], uploadFiles: UploadFiles) => {
  ElMessage.warning("只能上传一个简历，请先移除已选文件");
};

// 新增按钮
const addBtn = () => {
  tags.value = "0";
  dialog.title = "新增入所申请";
  dialog.width = 800;
  dialog.height = 810;
  addModel.id = undefined;
  Object.keys(addModel).forEach((key: any) => {
    if (key == "gender" || key == "lawyerType") return;
    (addModel as any)[key] = "";
  });
  addModel.gender = 1;
  addModel.lawyerType = 1;
  // 清空照片/简历
  photoImgUrl.value = [];
  photoOldUrl.value = [];
  photoFileList.value = [];
  resumeFileList.value = [];
  onShow();
  nextTick(() => {
    addForm.value?.resetFields();
    // 清空上传组件内部残留状态
    photoUploadRef.value?.clearimg?.();
    resumeUploadRef.value?.clearFiles();
  });
};

// 编辑按钮
const editBtn = async (row: OnboardingApplication) => {
  tags.value = "1";
  dialog.title = "编辑入所申请";
  dialog.width = 800;
  dialog.height = 810;
  onShow();
  nextTick(() => {
    Object.assign(addModel, row);
    // 第一步：清空上传组件内部残留状态和外部数据
    photoUploadRef.value?.clearimg?.();
    resumeUploadRef.value?.clearFiles();
    photoImgUrl.value = [];
    photoOldUrl.value = [];
    photoFileList.value = [];
    resumeFileList.value = [];
    // 第二步：等内部清空完成后，再按当前数据回显
    nextTick(() => {
      if (addModel.photoUrl) {
        let imgs = addModel.photoUrl.split(",");
        for (let i = 0; i < imgs.length; i++) {
          let img = { name: imgs[i], url: "" };
          img.url = getFileUrl(imgs[i]);
          photoFileList.value.push(img);
          photoOldUrl.value.push({ url: imgs[i] });
        }
      }
      if (addModel.resumeUrl) {
        let name = addModel.resumeUrl.split("/").pop() || "简历";
        resumeFileList.value = [{ name: name, url: addModel.resumeUrl }];
      }
    });
  });
};

// 提交表单（新增保存草稿 / 修改）
const commit = () => {
  addForm.value?.validate(async (valid) => {
    if (!valid) {
      ElMessage.warning("请完善姓名、性别、身份证号、手机号码等必填项");
      return;
    }
    try {
      let res = null;
      if (tags.value == "0") {
        res = await addApplicationApi(addModel);
      } else {
        res = await editApplicationApi(addModel.id!, addModel);
      }
      if (res && res.code == 200) {
        ElMessage.success(res.msg);
        await getList();
        onClose();
      }
    } catch (e) {
      ElMessage.error("保存失败，请检查后端接口");
    }
  });
};

// 提交审核
const submitBtn = async (row: OnboardingApplication) => {
  const confirm = await global.$myconfirm(`确定提交【${row.name}】的入所申请吗？提交后不可修改，等待主任审核`);
  if (confirm) {
    const res = await submitApplicationApi(row.id!);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
    }
  }
};

// ============ 材料管理 ============
const currentAppId = ref("");
// 材料列表（材料弹窗内展示）
const materialList = ref<OnboardingMaterial[]>([]);
// 新增材料表单
const materialForm = reactive({
  materialType: 1,
  fileUrl: "",
  certGetDate: "",
  remark: "",
});
const materialUploadRef = ref();
const materialFileList = ref<Array<UploadUserFile>>([]);

// 打开材料管理弹窗
const materialBtn = async (row: OnboardingApplication) => {
  currentAppId.value = row.id!;
  materialDialog.dialog.title = `材料管理【${row.name}】`;
  materialDialog.dialog.width = 950;
  materialDialog.dialog.height = 620;
  materialDialog.onShow();
  // 清空新增材料表单
  materialForm.materialType = 1;
  materialForm.fileUrl = "";
  materialForm.certGetDate = "";
  materialForm.remark = "";
  materialFileList.value = [];
  loadMaterialList();
};

// 加载材料列表
const loadMaterialList = async () => {
  const res = await getApplicationDetailApi(currentAppId.value);
  if (res && res.code == 200) {
    materialList.value = res.data.materialList || [];
  }
};

// 选择材料文件：上传成功后地址存入 materialForm.fileUrl
const materialFileChange = async (uploadFile: UploadFile) => {
  const raw = uploadFile.raw;
  if (!raw) return;
  if (raw.size / 1024 / 1024 > 10) {
    ElMessage.error("文件大小不能超过10MB");
    materialUploadRef.value?.clearFiles();
    return;
  }
  const formData = new FormData();
  formData.append("file", raw);
  const res = await uploadImageApi(formData);
  if (res && res.code == 200 && res.data) {
    materialForm.fileUrl = res.data;
    ElMessage.success("文件上传成功，请点击【添加材料】");
  } else {
    materialUploadRef.value?.clearFiles();
  }
};
// 移除材料文件
const materialFileRemove = () => {
  materialForm.fileUrl = "";
};
// 超出数量限制
const materialFileExceed = (files: File[], uploadFiles: UploadFiles) => {
  ElMessage.warning("只能选择一个文件，请先移除已选文件");
};

// 添加材料
const addMaterialBtn = async () => {
  if (!materialForm.fileUrl) {
    ElMessage.warning("请先选择并上传附件文件");
    return;
  }
  const res = await uploadMaterialApi(currentAppId.value, materialForm);
  if (res && res.code == 200) {
    ElMessage.success(res.msg || "材料添加成功");
    // 清空表单
    materialForm.materialType = 1;
    materialForm.fileUrl = "";
    materialForm.certGetDate = "";
    materialForm.remark = "";
    materialFileList.value = [];
    materialUploadRef.value?.clearFiles();
    loadMaterialList();
  }
};

// 删除材料
const deleteMaterialBtn = async (materialId: number) => {
  const confirm = await global.$myconfirm("确定删除该材料吗？");
  if (confirm) {
    const res = await delMaterialApi(currentAppId.value, materialId);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      loadMaterialList();
    }
  }
};

// ============ 详情 ============
const detailData = reactive<{ application: OnboardingApplication; materialList: OnboardingMaterial[] }>({
  application: {} as any,
  materialList: [],
});
// 查看详情
const detailBtn = async (row: OnboardingApplication) => {
  detailDialog.dialog.title = "入所申请详情";
  detailDialog.dialog.width = 1000;
  detailDialog.dialog.height = 700;
  detailDialog.onShow();
  const res = await getApplicationDetailApi(row.id!);
  if (res && res.code == 200) {
    detailData.application = res.data.application;
    detailData.materialList = res.data.materialList || [];
  }
};

// 审核通过后跳转律师档案页
const goLawyer = (row: OnboardingApplication) => {
  // 律师档案页路径按后端菜单实际配置调整
  router.push({ path: "/archive", query: { lawyerId: row.lawyerId } });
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
  const res = await getApplicationListApi(params);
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
