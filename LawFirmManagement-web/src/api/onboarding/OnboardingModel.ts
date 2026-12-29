// 入所申请表类型
export type OnboardingApplication = {
  id?: string;
  name: string;
  gender: number | string;
  birthDate?: string;
  nation?: string;
  politicalStatus?: string;
  idCard?: string;
  phone?: string;
  email?: string;
  address?: string;
  graduateSchool?: string;
  major?: string;
  education?: string;
  practiceCertNo?: string;
  qualificationGetDate?: string;
  lawyerType?: number | string;
  partTimeCompany?: string;
  businessSpecialty?: string;
  hireDate?: string;
  photoUrl?: string;
  resumeUrl?: string;
  status?: number;
  auditComment?: string;
  lawyerId?: string;
};

// 材料类型
export type OnboardingMaterial = {
  id?: number;
  materialType: number;
  fileUrl: string;
  certGetDate?: string;
  remark?: string;
};

// 详情返回结构
export type OnboardingDetail = {
  application: OnboardingApplication;
  materialList: OnboardingMaterial[];
};

// 列表查询参数
export type OnboardingListParm = {
  pageNum: number;
  pageSize: number;
  status?: number | string;
  name?: string;
  idCard?: string;
  total?: number;
};
