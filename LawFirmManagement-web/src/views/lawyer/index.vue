<template>
  <el-main>
    <!-- 搜索栏 -->
    <el-form :model="searchParm" :inline="true" size="default">
      <el-form-item>
        <el-input
          placeholder="请输入律师姓名"
          v-model="searchParm.name"
        ></el-input>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="searchBtn">搜索</el-button>
        <el-button icon="Close" @click="resetBtn" type="danger" plain
        >重置</el-button>
        <el-button v-if="global.$hasPerm(['sys:lawyer:add'])" icon="Plus" type="primary" @click="addBtn">新增</el-button>
      </el-form-item>
    </el-form>
    <!-- 表格 -->
    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column prop="name" label="姓名" align="center"></el-table-column>
      <el-table-column prop="gender" label="性别" align="center">
        <template #default="scope">
          <el-tag
            v-if="scope.row.gender == 1"
            type="primary"
            size="default"
            effect="dark"
          >男</el-tag
          >
          <el-tag
            v-if="scope.row.gender == 0"
            type="danger"
            size="default"
            effect="dark"
          >女</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="practiceCertNo" label="执业证号" align="center"></el-table-column>
      <el-table-column prop="phone" label="手机号码" align="center"></el-table-column>
      <el-table-column prop="email" label="邮箱" align="center"></el-table-column>
      <el-table-column prop="lawyerType" label="律师类型" align="center">
        <template #default="scope">
          {{scope.row.lawyerType===1?'专职律师':'兼职律师'}}
        </template>
      </el-table-column>
      <el-table-column prop="workStatus" label="在职状态" align="center">
        <template #default="scope">
          <el-tag
            v-if="scope.row.workStatus == 1"
            type="primary"
            size="default"
            effect="dark"
          >在职</el-tag
          >
          <el-tag
            v-if="scope.row.workStatus == 0"
            type="danger"
            size="default"
            effect="dark"
          >离职</el-tag>
        </template>
      </el-table-column>
      <el-table-column v-if="global.$hasPerm(['sys:lawyer:edit','sys:lawyer:record','sys:lawyer:delete'])" align="center" width="500" label="操作">
        <template #default="scope">
          <el-button
            v-if="global.$hasPerm(['sys:lawyer:edit'])"
            type="primary"
            icon="Edit"
            size="default"
            @click="editBtn(scope.row)"
          >编辑</el-button>
          <el-button
            v-if="global.$hasPerm(['sys:lawyer:detail'])"
            type="info"
            icon="View"
            size="default"
            @click="viewDetailBtn(scope.row.id)"
          >查看详情</el-button>
          <el-button
            v-if="global.$hasPerm(['sys:lawyer:record'])"
            type="success"
            icon="Setting"
            size="default"
            @click="completeBtn(scope.row.id)"
          >完善档案</el-button>
          <el-button
            v-if="global.$hasPerm(['sys:lawyer:transfer'])"
            type="warning"
            icon="Setting"
            size="default"
            @click="transferBtn(scope.row.id)"
          >转所记录</el-button>
          <el-button
            v-if="global.$hasPerm(['sys:lawyer:delete'])"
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
      :current-page.sync="searchParm.currentPage"
      :page-sizes="[10, 20, 40, 80, 100]"
      :page-size="searchParm.pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="searchParm.total"
      background
    >
    </el-pagination>

    <!-- 新增编辑 -->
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
          label-width="90px"
          :inline="false"
          size="default"
        >
          <el-row :gutter="16">
            <el-col :span="24">
              <el-form-item label="红底照片">
                <UploadImage
                  @getImg="getPhotoImg"
                  :fileList="photoFileList"
                  :oldUrl="photoOldUrl"
                  :limit="1"
                ></UploadImage>
              </el-form-item>
            </el-col>
          </el-row>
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
                  <el-radio :label="0">女</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="民族">
                <el-input v-model="addModel.nation"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="出生日期">
                <el-date-picker v-model="addModel.birthDate" type="date" placeholder="选择日期" style="width:100%"/>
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
                  <el-option label="大专" value="大专"/>
                  <el-option label="本科" value="本科"/>
                  <el-option label="硕士" value="硕士"/>
                  <el-option label="博士" value="博士"/>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="政治面貌">
                <el-input v-model="addModel.politicalStatus"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="入党时间">
                <el-date-picker v-model="addModel.partyTime" type="date" placeholder="选择日期" style="width:100%"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="身份证号">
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
              <el-form-item prop="email" label="邮箱">
                <el-input v-model="addModel.email"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="住址">
                <el-input v-model="addModel.address"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="practiceCertNo" label="执业证号">
                <el-input v-model="addModel.practiceCertNo"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="获资日期">
                <el-date-picker v-model="addModel.qualificationGetDate" type="date" placeholder="选择日期" style="width:100%"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="lawyerType" label="律师类型">
                <el-select v-model="addModel.lawyerType" style="width:100%">
                  <el-option label="专职律师" :value="1"/>
                  <el-option label="兼职律师" :value="2"/>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="入职时间">
                <el-date-picker v-model="addModel.hireDate" type="date" placeholder="选择日期" style="width:100%"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="workStatus" label="在职状态">
                <el-select v-model="addModel.workStatus" style="width:100%">
                  <el-option label="在职" :value="1"/>
                  <el-option label="离职" :value="0"/>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="是否合伙">
                <el-select v-model="addModel.isPartner" style="width:100%">
                  <el-option label="是" :value="1"/>
                  <el-option label="否" :value="0"/>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="兼职单位">
                <el-input v-model="addModel.partTimeCompany"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="政协成员">
                <el-select v-model="addModel.isCpcOrCommittee" style="width:100%">
                  <el-option label="是" :value="1"/>
                  <el-option label="否" :value="0"/>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="businessSpecialty" label="业务特长">
                <el-input v-model="addModel.businessSpecialty"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="24">
              <el-form-item label="获奖记录">
                <el-input v-model="addModel.awardRecord" type="textarea" rows="2"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="24">
              <el-form-item label="处罚记录">
                <el-input v-model="addModel.punishRecord" type="textarea" rows="2"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="24">
              <el-form-item label="备注">
                <el-input v-model="addModel.remark" type="textarea" rows="2"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
    </SysDialog>

    <!-- ========== 完善档案 外层主弹窗（Tabs多标签） ========== -->
    <SysDialog
      title="律师完整档案管理"
      :width="archiveDialog.dialog.width"
      :height="archiveDialog.dialog.height"
      :visible="archiveDialog.dialog.visible"
      :show-confirm="false"
      :show-cancel="false"
      @on-close="closeArchiveDialog"
    >
      <template #content>
        <el-tabs v-model="activeTab" type="card">
          <!-- 1.社会职务信息 -->
          <el-tab-pane label="社会职务信息" name="social">
            <el-button
              type="primary"
              icon="Plus"
              @click="addSocialBtn"
            >新增社会职务</el-button>
            <el-table :data="socialList" border stripe style="margin-top:12px" max-height="450">
              <el-table-column prop="postName" label="职务名称" align="center"/>
              <el-table-column prop="orgName" label="任职单位" align="center"/>
              <el-table-column prop="startDate" label="任职开始" align="center"/>
              <el-table-column prop="endDate" label="任职结束" align="center"/>
              <el-table-column prop="remark" label="备注" align="center"/>
              <el-table-column label="操作" align="center" width="240">
                <template #default="scope">
                  <el-button
                    size="small"
                    type="primary"
                    @click="editSocialBtn(scope.row)"
                  >编辑</el-button>
                  <el-button
                    size="small"
                    type="danger"
                    @click="deleteSocialBtn(scope.row.id)"
                  >删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <!-- 2.证书信息 -->
          <el-tab-pane label="证书信息" name="cert">
            <el-button
              type="primary"
              icon="Plus"
              @click="addCertBtn"
            >新增证书</el-button>
            <el-table :data="certList" border stripe style="margin-top:12px" max-height="450">
              <el-table-column prop="certName" label="证书名称" align="center"/>
              <el-table-column prop="certGetDate" label="取得日期" align="center"/>
<!--              <el-table-column prop="fileUrl" label="附件地址" align="center"/>-->
              <el-table-column prop="image" label="证书照片" align="center">
                <template #default="scope">
                  <el-image
                    v-if="scope.row.fileUrl"
                    style="width: 100px; height: 60px"
                    :src="imgbase + scope.row.fileUrl.split(',')[0]"
                  ></el-image>
                </template>
              </el-table-column>
              <el-table-column prop="remark" label="备注" align="center"/>
              <el-table-column label="操作" align="center" width="240">
                <template #default="scope">
                  <el-button
                    size="small"
                    type="primary"
                    @click="editCertBtn(scope.row)"
                  >编辑</el-button>
                  <el-button
                    size="small"
                    type="danger"
                    @click="deleteCertBtn(scope.row.id)"
                  >删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <!-- 3.学术成果(论文)信息 -->
          <el-tab-pane label="学术成果(论文)信息" name="paper">
            <el-button
              type="primary"
              icon="Plus"
              @click="addPaperBtn"
            >新增论文成果</el-button>
            <el-table :data="paperList" border stripe style="margin-top:12px" max-height="450">
              <el-table-column prop="paperTitle" label="论文标题" align="center"/>
              <el-table-column prop="publishDate" label="发表时间" align="center"/>
              <el-table-column prop="periodical" label="期刊名称" align="center"/>
              <el-table-column prop="publisher" label="出版社" align="center"/>
              <el-table-column label="操作" align="center" width="240">
                <template #default="scope">
                  <el-button
                    size="small"
                    type="primary"
                    @click="editPaperBtn(scope.row)"
                  >编辑</el-button>
                  <el-button
                    size="small"
                    type="danger"
                    @click="deletePaperBtn(scope.row.id)"
                  >删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <!-- 4.法律顾问信息 -->
          <el-tab-pane label="法律顾问信息" name="consult">
            <el-button
              type="primary"
              icon="Plus"
              @click="addConsultBtn"
            >新增顾问单位</el-button>
            <el-table :data="consultList" border stripe style="margin-top:12px" max-height="450">
              <el-table-column prop="companyName" label="顾问单位" align="center"/>
              <el-table-column prop="startDate" label="服务起始" align="center"/>
              <el-table-column prop="endDate" label="服务截止" align="center"/>
              <el-table-column prop="serviceContent" label="服务内容" align="center"/>
              <el-table-column label="操作" align="center" width="240">
                <template #default="scope">
                  <el-button
                    size="small"
                    type="primary"
                    @click="editConsultBtn(scope.row)"
                  >编辑</el-button>
                  <el-button
                    size="small"
                    type="danger"
                    @click="deleteConsultBtn(scope.row.id)"
                  >删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </template>
    </SysDialog>

    <!-- ========== 二级弹窗：社会职务 ========== -->
    <SysDialog
      :title="socialDialog.dialog.title"
      :width="socialDialog.dialog.width"
      :height="socialDialog.dialog.height"
      :visible="socialDialog.dialog.visible"
      @on-close="socialDialog.onClose"
      @on-confirm="submitSocial"
    >
      <template #content>
        <el-form :model="socialForm" ref="socialFormRef" label-width="100px" :rules="socialRules">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item prop="postName" label="职务名称">
                <el-input v-model="socialForm.postName"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="orgName" label="任职单位">
                <el-input v-model="socialForm.orgName"/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="任职开始">
                <el-date-picker v-model="socialForm.startDate" type="date" style="width:100%"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="任职结束">
                <el-date-picker v-model="socialForm.endDate" type="date" style="width:100%"/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="备注">
            <el-input v-model="socialForm.remark" type="textarea" rows="3"/>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- ========== 二级弹窗：证书 ========== -->
    <SysDialog
      :title="certDialog.dialog.title"
      :width="certDialog.dialog.width"
      :height="certDialog.dialog.height"
      :visible="certDialog.dialog.visible"
      @on-close="certDialog.onClose"
      @on-confirm="submitCert"
    >
      <template #content>
        <el-form :model="certForm" ref="certFormRef" label-width="100px" :rules="certRules">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item prop="certName" label="证书名称">
                <el-input v-model="certForm.certName"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="取得日期">
                <el-date-picker v-model="certForm.certGetDate" type="date" style="width:100%"/>
              </el-form-item>
            </el-col>
          </el-row>
<!--          <el-form-item label="附件地址">-->
<!--            <el-input v-model="certForm.fileUrl"/>-->
<!--          </el-form-item>-->
          <el-form-item prop="certForm.fileUrl" label="证书上传:">
            <UploadImage
              @getImg="getImg"
              ref="uploadRef"
              :fileList="fileList"
              :oldUrl="oldUrl"
            ></UploadImage>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="certForm.remark" type="textarea" rows="3"/>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- ========== 二级弹窗：论文 ========== -->
    <SysDialog
      :title="paperDialog.dialog.title"
      :width="paperDialog.dialog.width"
      :height="paperDialog.dialog.height"
      :visible="paperDialog.dialog.visible"
      @on-close="paperDialog.onClose"
      @on-confirm="submitPaper"
    >
      <template #content>
        <el-form :model="paperForm" ref="paperFormRef" label-width="100px" :rules="paperRules">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item prop="paperTitle" label="论文标题">
                <el-input v-model="paperForm.paperTitle"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="发表时间">
                <el-date-picker v-model="paperForm.publishDate" type="date" style="width:100%"/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="期刊名称">
                <el-input v-model="paperForm.periodical"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="出版社">
                <el-input v-model="paperForm.publisher"/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="附件地址">
            <el-input v-model="paperForm.fileUrl"/>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="paperForm.remark" type="textarea" rows="2"/>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- ========== 二级弹窗：法律顾问 ========== -->
    <SysDialog
      :title="consultDialog.dialog.title"
      :width="consultDialog.dialog.width"
      :height="consultDialog.dialog.height"
      :visible="consultDialog.dialog.visible"
      @on-close="consultDialog.onClose"
      @on-confirm="submitConsult"
    >
      <template #content>
        <el-form :model="consultForm" ref="consultFormRef" label-width="100px" :rules="consultRules">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item prop="companyName" label="顾问单位">
                <el-input v-model="consultForm.companyName"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="服务起始">
                <el-date-picker v-model="consultForm.startDate" type="date" style="width:100%"/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="服务截止">
                <el-date-picker v-model="consultForm.endDate" type="date" style="width:100%"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="合同附件">
                <el-input v-model="consultForm.contractUrl"/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="服务内容">
            <el-input v-model="consultForm.serviceContent" type="textarea" rows="2"/>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="consultForm.remark" type="textarea" rows="2"/>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- ========== 档案详情 只读弹窗 ========== -->
    <SysDialog
      title="查看律师档案详情"
      :width="detailDialog.dialog.width"
      :height="detailDialog.dialog.height"
      :visible="detailDialog.dialog.visible"
      :show-confirm="false"
      :show-cancel="false"
      @on-close="detailDialog.onClose"
    >
      <template #content>
        <el-row :gutter="20" style="margin-bottom: 20px">
          <el-col :span="5" style="text-align: center">
            <el-image
              v-if="photoShowUrl"
              :src="photoShowUrl"
              :preview-src-list="[photoShowUrl]"
              preview-teleported
              fit="cover"
              style="width: 140px; height: 190px; border: 1px solid #dcdfe6"
            />
            <div
              v-else
              style="width: 140px; height: 190px; border: 1px dashed #dcdfe6; line-height: 190px; color: #909399; display: inline-block"
            >暂无照片</div>
          </el-col>
          <el-col :span="19">
            <el-descriptions title="基础信息" :column="3" border>
              <el-descriptions-item label="姓名">{{ detailData.lawyer?.name }}</el-descriptions-item>
              <el-descriptions-item label="性别">{{ detailData.lawyer?.gender==='1'?'男':'女' }}</el-descriptions-item>
              <el-descriptions-item label="执业证号">{{ detailData.lawyer?.practiceCertNo }}</el-descriptions-item>
              <el-descriptions-item label="手机号码">{{ detailData.lawyer?.phone }}</el-descriptions-item>
              <el-descriptions-item label="邮箱">{{ detailData.lawyer?.email }}</el-descriptions-item>
              <el-descriptions-item label="律师类型">{{ detailData.lawyer?.lawyerType==='1'?'专职律师':'兼职律师' }}</el-descriptions-item>
              <el-descriptions-item label="业务特长" :span="3">{{ detailData.lawyer?.businessSpecialty }}</el-descriptions-item>
            </el-descriptions>
          </el-col>
        </el-row>

        <el-tabs v-model="detailActiveTab" type="card">
          <el-tab-pane label="社会职务" name="social">
            <el-table :data="detailData.socialPostList" border stripe max-height="350">
              <el-table-column prop="postName" label="职务名称" align="center"/>
              <el-table-column prop="orgName" label="任职单位" align="center"/>
              <el-table-column prop="startDate" label="开始时间" align="center"/>
              <el-table-column prop="endDate" label="结束时间" align="center"/>
              <el-table-column prop="remark" label="备注" align="center"/>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="证书信息" name="cert">
            <el-table :data="detailData.certList" border stripe max-height="350">
              <el-table-column prop="certName" label="证书名称" align="center"/>
              <el-table-column prop="certGetDate" label="取得日期" align="center"/>
              <el-table-column prop="fileUrl" label="附件" align="center"/>
              <el-table-column prop="remark" label="备注" align="center"/>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="学术成果" name="paper">
            <el-table :data="detailData.paperList" border stripe max-height="350">
              <el-table-column prop="paperTitle" label="论文标题" align="center"/>
              <el-table-column prop="publishDate" label="发表时间" align="center"/>
              <el-table-column prop="periodical" label="期刊" align="center"/>
              <el-table-column prop="publisher" label="出版社" align="center"/>
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="法律顾问" name="consult">
            <el-table :data="detailData.consultList" border stripe max-height="350">
              <el-table-column prop="companyName" label="顾问单位" align="center"/>
              <el-table-column prop="startDate" label="开始" align="center"/>
              <el-table-column prop="endDate" label="结束" align="center"/>
              <el-table-column prop="serviceContent" label="服务内容" align="center"/>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import { nextTick, onMounted, reactive, ref,computed } from "vue";
import UploadImage from "@/components/UploadImage.vue";
import SysDialog from "@/components/SysDialog.vue";
import useDialog from "@/hooks/useDialog";
import {ElMessage, type FormInstance, type UploadUserFile} from "element-plus";
import { type NewType } from "@/type/BaseType.ts";
import { addApi,editApi,deleteApi,getListApi} from "@/api/lawyer/index.ts";
import {type Lawyer} from "@/api/lawyer/lawyer.ts";
import useInstance from "@/hooks/useInstance";
import { type LawyerSocialPost, type LawyerCertificate, type LawyerPaper, type LawyerLegalConsult, type LawyerDetailVO } from "@/api/lawyer/lawyer.ts";
import {
  addSocialPostApi, editSocialPostApi, delSocialPostApi,
  addCertApi, editCertApi, delCertApi,
  addPaperApi, editPaperApi, delPaperApi,
  addConsultApi, editConsultApi, delConsultApi,
  getLawyerDetailApi
} from "@/api/lawyer/index.ts";
// 关键！缺少这一行会飘红
import { useRouter } from "vue-router";
const router = useRouter()
const {global} = useInstance()



//表单ref属性
const addForm = ref<FormInstance>();
//弹框属性
const { dialog, onClose, onShow } = useDialog();

// 外层弹窗：【完善档案 - 律师完整档案管理】
const archiveDialog = useDialog()
// 档案详情弹窗
const detailDialog = useDialog()


// ============ 完善档案 外层弹窗 ============
const activeTab = ref('social');
const currentLawyerId = ref<string>('');


const closeArchiveDialog = () => {
   archiveDialog.onClose()
}

// ============ 统一加载四类档案数据 ============
const lawyer = ref<Lawyer>()
const socialList = ref<LawyerSocialPost[]>([]);
const certList = ref<LawyerCertificate[]>([]);
const paperList = ref<LawyerPaper[]>([]);
const consultList = ref<LawyerLegalConsult[]>([]);

const loadAllArchiveData = async () => {
  const res = await getLawyerDetailApi(currentLawyerId.value);
  if (res && res.code == 200) {
    lawyer.value = res.data.lawyer
    socialList.value = res.data.socialPostList || [];
    certList.value = res.data.certList || [];
    paperList.value = res.data.paperList || [];
    consultList.value = res.data.consultList || [];
  }
};

// ============ 社会职务模块 ============
const socialDialog = useDialog();
const socialFormRef = ref<FormInstance>();
const socialTag = ref('0');
const socialForm = reactive<LawyerSocialPost>({
  lawyerId: '',
  postName: '',
  orgName: '',
  startDate: '',
  endDate: '',
  remark: ''
});
const socialRules = reactive({
  postName: [{ required: true, message: '请填写职务名称', trigger: 'blur' }],
  orgName: [{ required: true, message: '请填写任职单位', trigger: 'blur' }]
});
// 新增社会职务
const addSocialBtn = () => {
  socialTag.value = '0';
  socialDialog.dialog.title = '新增社会职务';
  socialDialog.dialog.width = 680
  socialDialog.dialog.height = 460
  socialForm.id = undefined;
  socialForm.lawyerId = currentLawyerId.value;
  socialForm.postName = '';
  socialForm.orgName = '';
  socialForm.startDate = '';
  socialForm.endDate = '';
  socialForm.remark = '';
  socialDialog.onShow();
};

// 编辑社会职务
const editSocialBtn = (row: LawyerSocialPost) => {
  socialTag.value = '1';
  socialDialog.dialog.title = '编辑社会职务';
  socialDialog.dialog.width = 680
  socialDialog.dialog.height = 460
  // 回显
  Object.assign(socialForm, row);
  socialDialog.onShow();
};

const submitSocial = () => {
  socialFormRef.value?.validate(async (valid) => {
    if (valid) {
      let res;
      if (socialTag.value == '0') {
        res = await addSocialPostApi(socialForm);
      } else {
        res = await editSocialPostApi(socialForm);
      }
      if (res && res.code == 200) {
        ElMessage.success(res.msg);
        socialDialog.onClose();
        loadAllArchiveData();
      }
    }
  });
};

const deleteSocialBtn = async (id: number) => {
  const confirm = await global.$myconfirm('确定删除该条社会职务记录吗？');
  if (confirm) {
    let res = await delSocialPostApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      loadAllArchiveData();
    }
  }
};

// ============ 证书模块 ============
const certDialog = useDialog();
const certFormRef = ref<FormInstance>();
const certTag = ref('0');
const certForm = reactive<LawyerCertificate>({
  lawyerId: '',
  certName: '',
  certGetDate: '',
  fileUrl: '',
  remark: ''
});
const certRules = reactive({
  certName: [{ required: true, message: '请填写证书名称', trigger: 'blur' }]
});

const imgbase = computed(() => {
  return process.env.BASE_API_IMG;
});
const addRef = ref<FormInstance>();
//图片上传ref属性
const uploadRef = ref();
//图片回显的数据
const fileList = ref<Array<UploadUserFile>>([]);
//图片默认的url
const oldUrl = ref<Array<{ url: string }>>([]);
const imgUrl = ref<Array<{ url: string }>>([]);
//图片上传返回: /images/11.png,/images/22.png
const getImg = (img: NewType) => {
  console .log(img);
  imgUrl.value = oldUrl.value.concat(img.newImgUrl);
  if (img.deleteUrl.length > 0) {
    //删除数据
    let newArr = imgUrl.value.filter(
      (x) => !img.deleteUrl.some((item) => x.url == item.url)
    );
    imgUrl.value = newArr;
  }
  let url = "";
  //图片地址转为逗号分隔的字符串  aa.png,bb.png,
  for (let k = 0; k < imgUrl.value.length; k++) {
    url = url + imgUrl.value[k].url + ",";
  }
  //去掉字符串最后一个逗号
  certForm.fileUrl = url.substring(0, url.lastIndexOf(","));
};

// ============ 红底照片上传 ============
//图片回显的数据
const photoFileList = ref<Array<UploadUserFile>>([]);
//图片默认的url
const photoOldUrl = ref<Array<{ url: string }>>([]);
const photoImgUrl = ref<Array<{ url: string }>>([]);
//照片上传回调：把上传/删除后的url拼到 addModel.photoUrl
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


// 新增证书
const addCertBtn = () => {
  certTag.value = '0';
  certDialog.dialog.title = '新增证书';
  certDialog.dialog.width = 680
  certDialog.dialog.height= 460
  certForm.id = undefined;
  certForm.lawyerId = currentLawyerId.value;
  certForm.certName = '';
  certForm.certGetDate = '';
  certForm.fileUrl = '';
  certForm.remark = '';
  imgUrl.value = [];
  oldUrl.value = []
  fileList.value = [];
  certDialog.onShow();
};

const editCertBtn = (row: LawyerCertificate) => {
  certTag.value = '1';
  imgUrl.value = [];
  oldUrl.value = [];
  fileList.value = [];
  certDialog.dialog.title = '编辑证书';
  certDialog.dialog.width = 680
  certDialog.dialog.height= 460
  certDialog.onShow();
  nextTick(() => {
    Object.assign(certForm, row);
    //图片回显
    if (certForm.fileUrl) {
      //逗号转换为数组  11.png，22.png
      let imgs = certForm.fileUrl.split(",");
      for (let i = 0; i < imgs.length; i++) {
        let img = { name: "", url: "" };
        img.name = imgs[i];
        img.url = imgbase.value + imgs[i];
        // img.url = "http://localhost:8088" + imgs[i];
        fileList.value.push(img);
        oldUrl.value.push({ url: imgs[i] });
      }
    }
  });
};

const submitCert = () => {
  certFormRef.value?.validate(async (valid) => {
    if (valid) {
      let res;
      if (certTag.value == '0') {
        res = await addCertApi(certForm);
      } else {
        res = await editCertApi(certForm);
      }
      if (res && res.code == 200) {
        ElMessage.success(res.msg);
        certDialog.onClose();
        loadAllArchiveData();
      }
    }
  });
};

const deleteCertBtn = async (id: number) => {
  const confirm = await global.$myconfirm('确定删除该条证书记录吗？');
  if (confirm) {
    let res = await delCertApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      loadAllArchiveData();
    }
  }
};

// ============ 论文模块 ============
const paperDialog = useDialog();
const paperFormRef = ref<FormInstance>();
const paperTag = ref('0');
const paperForm = reactive<LawyerPaper>({
  lawyerId: '',
  paperTitle: '',
  publishDate: '',
  periodical: '',
  publisher: '',
  fileUrl: '',
  remark: ''
});
const paperRules = reactive({
  paperTitle: [{ required: true, message: '请填写论文标题', trigger: 'blur' }]
});

const addPaperBtn = () => {
  paperTag.value = '0';
  paperDialog.dialog.title = '新增论文成果';
  paperDialog.dialog.width = 480
  paperDialog.dialog.height = 460
  paperForm.id = undefined;
  paperForm.lawyerId = currentLawyerId.value;
  paperForm.paperTitle = '';
  paperForm.publishDate = '';
  paperForm.periodical = '';
  paperForm.publisher = '';
  paperForm.fileUrl = '';
  paperForm.remark = '';
  paperDialog.onShow();
};

const editPaperBtn = (row: LawyerPaper) => {
  paperTag.value = '1';
  paperDialog.dialog.title = '编辑论文成果';
  paperDialog.dialog.width = 480
  paperDialog.dialog.height = 460
  Object.assign(paperForm, row);
  paperDialog.onShow();
};

const submitPaper = () => {
  paperFormRef.value?.validate(async (valid) => {
    if (valid) {
      let res;
      if (paperTag.value == '0') {
        res = await addPaperApi(paperForm);
      } else {
        res = await editPaperApi(paperForm);
      }
      if (res && res.code == 200) {
        ElMessage.success(res.msg);
        paperDialog.onClose();
        loadAllArchiveData();
      }
    }
  });
};

const deletePaperBtn = async (id: number) => {
  const confirm = await global.$myconfirm('确定删除该条论文记录吗？');
  if (confirm) {
    let res = await delPaperApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      loadAllArchiveData();
    }
  }
};

// ============ 法律顾问模块 ============
const consultDialog = useDialog();
const consultFormRef = ref<FormInstance>();
const consultTag = ref('0');
const consultForm = reactive<LawyerLegalConsult>({
  lawyerId: '',
  companyName: '',
  startDate: '',
  endDate: '',
  serviceContent: '',
  contractUrl: '',
  remark: ''
});
const consultRules = reactive({
  companyName: [{ required: true, message: '请填写顾问单位名称', trigger: 'blur' }]
});

const addConsultBtn = () => {
  consultTag.value = '0';
  consultDialog.dialog.title = '新增顾问单位';
  consultDialog.dialog.width = 680
  consultDialog.dialog.height = 460
  consultForm.id = undefined;
  consultForm.lawyerId = currentLawyerId.value;
  consultForm.companyName = '';
  consultForm.startDate = '';
  consultForm.endDate = '';
  consultForm.serviceContent = '';
  consultForm.contractUrl = '';
  consultForm.remark = '';
  consultDialog.onShow();
};

const editConsultBtn = (row: LawyerLegalConsult) => {
  consultTag.value = '1';
  consultDialog.dialog.title = '编辑顾问单位';
  consultDialog.dialog.width = 680
  consultDialog.dialog.height = 460
  Object.assign(consultForm, row);
  consultDialog.onShow();
};

const submitConsult = () => {
  consultFormRef.value?.validate(async (valid) => {
    if (valid) {
      let res;
      if (consultTag.value == '0') {
        res = await addConsultApi(consultForm);
      } else {
        res = await editConsultApi(consultForm);
      }
      if (res && res.code == 200) {
        ElMessage.success(res.msg);
        consultDialog.onClose();
        loadAllArchiveData();
      }
    }
  });
};
// 删除顾问单位记录
const deleteConsultBtn = async (id: number) => {
  const confirm = await global.$myconfirm('确定删除该条顾问单位记录吗？');
  if (confirm) {
    let res = await delConsultApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      loadAllArchiveData();
    }
  }
};

// ============ 查看档案详情 ============
const detailActiveTab = ref('social');
const detailData = reactive<LawyerDetailVO>({
  lawyer: {} as any,
  socialPostList: [],
  certList: [],
  paperList: [],
  consultList: [],
  transferList: []
});

// 详情弹窗照片显示地址（拼接图片服务器前缀，多图取第一张）
const photoShowUrl = computed(() => {
  const url = detailData.lawyer?.photoUrl;
  if (!url) return "";
  return imgbase.value + url.split(",")[0];
});

// 查看详情
const viewDetailBtn = async (id: string) => {
  detailDialog.dialog.title = '律师档案详情';
  detailDialog.dialog.width = 1150
  detailDialog.dialog.height= 750
  detailDialog.dialog.visible = true
  detailActiveTab.value = 'social';
  const res = await getLawyerDetailApi(id);
  if (res && res.code == 200) {
    Object.assign(detailData, res.data);
    detailDialog.onShow();
  }
};

//搜索栏绑定对象
const searchParm = reactive({
  name: "",
  currentPage: 1,
  pageSize: 10,
  total: 0,
});
//新增绑定对象
const addModel = reactive({
  id:"",
  name: "",
  gender: "",
  nation:"",
  birthDate:"",
  graduateSchool:"",
  major:"",
  education:"",
  politicalStatus:"",
  partyTime:"",
  idCard:"",
  phone: "",
  email: "",
  address:"",
  practiceCertNo:"",
  qualificationGetDate:"",
  businessSpecialty:"",
  isPartner:"",
  hireDate:"",
  lawyerType: "",
  partTimeCompany:"",
  isCpcOrCommittee:"",
  awardRecord:"",
  punishRecord:"",
  workStatus: "",
  remark:"",
  photoUrl:"",
  resumeUrl:"",
  firstSocialDate:"",
  socialNo:""
});
//表单验证规则
const rules = reactive({
  name: [
    {
      required: true,
      trigger: ["blur", "change"],
      message: "请输入姓名",
    },
  ],
  gender: [
    {
      required: true,
      trigger: ["blur", "change"],
      message: "请选择性别",
    },
  ],
  phone: [
    {
      required: true,
      trigger: ["blur", "change"],
      message: "请输入电话",
    },
  ],
  email: [
    {
      required: true,
      trigger: ["blur", "change"],
      message: "请输入email",
    },
  ]
});

const tags = ref('')
//新增按钮
const addBtn = () => {
  tags.value = '0'
  dialog.title = "新增";
  dialog.width = 750;
  dialog.height = 920;
  addModel.id = "";
  //清空红底照片
  photoImgUrl.value = [];
  photoOldUrl.value = [];
  photoFileList.value = [];
  //显示弹框
  onShow();
  //清空表单
  addForm.value?.resetFields();
};

//编辑
const editBtn = async(row: Lawyer) => {
  tags.value = '1'
  dialog.title = "编辑";
  dialog.width = 750;
  dialog.height = 920;
  //显示弹框
  onShow();
  nextTick(() => {
    //数据回显
    Object.assign(addModel, row);
    //红底照片回显
    photoImgUrl.value = [];
    photoOldUrl.value = [];
    photoFileList.value = [];
    if (addModel.photoUrl) {
      //逗号转换为数组  11.png,22.png
      let imgs = addModel.photoUrl.split(",");
      for (let i = 0; i < imgs.length; i++) {
        let img = { name: "", url: "" };
        img.name = imgs[i];
        img.url = imgbase.value + imgs[i];
        photoFileList.value.push(img);
        photoOldUrl.value.push({ url: imgs[i] });
      }
    }
  });
  //清空表单
  addForm.value?.resetFields();
}


// 完善档案
const completeBtn = (id:string) =>{
  console.log('id:'+id)
  archiveDialog.dialog.title = "律师完整档案管理"
  currentLawyerId.value = id;
  activeTab.value = 'social';
  archiveDialog.dialog.width=1140
  archiveDialog.dialog.height=750
  archiveDialog.dialog.visible = true;
  archiveDialog.onShow() //打开外层tabs弹窗
  loadAllArchiveData();
}

// 转所记录
const transferBtn = (id:number)=>{
  console.log('id:'+id)
  console.log('转所记录')
  router.push({
    path:'/transfer',
    query:{
      lawyerId: id
    }
  })
}
//删除
const deleteBtn = async(id: number) => {
  console.log(id);
  const confirm = await global.$myconfirm('确定删除该数据吗?')
  if(confirm){
    let res = await deleteApi(id)
    if(res && res.code == 200){
      ElMessage.success(res.msg)
      await getList()
    }
  }
};

//提交表单
const commit = () => {
  //验证表单
  addForm.value?.validate(async (valid) => {
    console.log(addModel)
    if (valid) {
      let res = null;
      if(tags.value == '0'){
        res = await addApi(addModel);
      }else{
        res = await editApi(addModel)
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
const tableList = ref([]);
//查询表格数据
const getList = async () => {
  let res = await getListApi(searchParm);
  if (res && res.code == 200) {
    tableList.value = res.data.records;
    searchParm.total = res.data.total;
  }
};
//页容量改变时触发
const sizeChange = (size: number) => {
  searchParm.pageSize = size;
  getList();
};
//页数改变时触发
const currentChange = (page: number) => {
  searchParm.currentPage = page;
  getList();
};
//表格高度
const tableHeight = ref(0);
//搜索按钮点击事件
const searchBtn = () => {
  getList();
};
//重置按钮点击事件
const resetBtn = () => {
  searchParm.name = "";
  searchParm.currentPage = 1;
  getList();
};
onMounted(() => {
  getList();
  nextTick(() => {
    tableHeight.value = window.innerHeight - 240;
  });
});
</script>

<style scoped></style>
