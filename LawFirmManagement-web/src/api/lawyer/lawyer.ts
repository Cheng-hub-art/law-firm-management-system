export type Lawyer = {
  id:string;
  name:string;
  gender:string;
  nation?:string;
  birthDate?:string;
  graduateSchool?:string;
  major?:string;
  education?: string;
  politicalStatus?: string;
  partyTime?: string;
  idCard?: string;
  phone?: string;
  email?: string;
  address?: string;
  practiceCertNo?: string;
  qualificationGetDate?: string;
  businessSpecialty?: string;
  isPartner?: string;
  hireDate?: string;
  lawyerType?: string;
  partTimeCompany?: string;
  isCpcOrCommittee?: string;
  awardRecord?: string;
  punishRecord?: string;
  workStatus?: string;
  remark?: string;
  photoUrl?: string;
  resumeUrl?: string;
  firstSocialDate?: string;
  socialNo?: string;
}

export type LawyerParam = {
  currentPage:number;
  pageSize:number;
  name:string;
  total:number;
}

// 转所记录类型
export type TransferRecord = {
  id: string
  lawyerId: string
  //律师姓名（列表接口连表返回，搜索模式展示用）
  lawyerName: string
  transferType: string
  oldOrg?: string
  newOrg?: string
  transferDate?: string
  approvalFileUrl?: string
  status: string
  remark?: string
}


/**
 * 社会职务信息
 */
export type LawyerSocialPost = {
  id?: number
  // 关联律师ID
  lawyerId: string
  // 职务名称
  postName: string
  // 任职单位
  orgName: string
  // 任职开始时间
  startDate?: string
  // 任职结束时间
  endDate?: string
  // 备注
  remark?: string
}

/**
 * 证书信息
 */
export type LawyerCertificate = {
  id?: number
  lawyerId: string
  // 证书名称
  certName: string
  // 取得日期
  certGetDate?: string
  // 附件地址
  fileUrl?: string
  // 备注
  remark?: string
}

/**
 * 学术成果(论文)
 */
export type LawyerPaper = {
  id?: number
  lawyerId: string
  // 论文标题
  paperTitle: string
  // 发表时间
  publishDate?: string
  // 期刊名称
  periodical?: string
  // 出版社
  publisher?: string
  // 论文附件
  fileUrl?: string
  // 备注
  remark?: string
}

/**
 * 法律顾问单位信息
 */
export type LawyerLegalConsult = {
  id?: number
  lawyerId: string
  // 顾问单位名称
  companyName: string
  // 服务起始时间
  startDate?: string
  // 服务截止时间
  endDate?: string
  // 服务内容
  serviceContent?: string
  // 合同附件地址
  contractUrl?: string
  // 备注
  remark?: string
}



/**
 * 律师档案详情VO（完善档案/详情接口返回整合对象）
 */
export type LawyerDetailVO = {
  lawyer: Lawyer
  socialPostList: LawyerSocialPost[]
  certList: LawyerCertificate[]
  paperList: LawyerPaper[]
  consultList: LawyerLegalConsult[]
  transferList: TransferRecord[]
}
