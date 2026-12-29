// 合同
export type Contract = {
  id?: number
  contractNo?: string
  contractDate?: string
  lawyerId?: number
  // 列表接口连表返回的律师姓名
  lawyerName?: string
  isReturned?: number
  returnDate?: string
  clientName?: string
  clientPhone?: string
  contractType?: number
  caseCause?: string
  billingType?: number
  contractAmount?: number
  manageFee?: number
  caseAmount?: number
  payTime?: string
  remark?: string
  directorFilled?: number
  status?: number
  terminateFileUrl?: string
  terminateTime?: string
  returnPdfUrl?: string
  returnTime?: string
}

// 合同列表查询参数
export type ContractListParm = {
  pageNum: number
  pageSize: number
  total: number
  contractNo?: string
  clientName?: string
  lawyerId?: number
  contractType?: number
  billingType?: number
  status?: number
  startDate?: string
  endDate?: string
}

// 主任填写参数(蓝色字段)
export type ContractDirectorParm = {
  manageFee?: number
  caseAmount?: number
  payTime?: string
  remark?: string
}

// 合同变更记录
export type ContractChangeRecord = {
  id?: number
  contractId?: number
  changeType?: number
  changeAmount?: number
  manageFeeChange?: number
  situationDesc?: string
  situationFileUrl?: string
  createBy?: number
  createTime?: string
}

// 合同详情(含变更历史)
export type ContractDetail = {
  contract: Contract
  changeList: ContractChangeRecord[]
}

// 发票月度录入
export type InvoiceMonthlyRecord = {
  id?: number
  lawyerId?: number
  billMonth?: string
  invoiceAmount?: number
  remark?: string
}

// 通用统计行
export type StatsRow = {
  month?: string
  contractType?: number
  lawyerId?: number
  lawyerName?: string
  amount?: number
  caseCount?: number
}

// 发票明细行(month/lawyerId为空=合计行)
export type InvoiceDetailRow = {
  month?: string
  lawyerId?: number
  lawyerName?: string
  invoiceAmount?: number
}

// 统计查询参数
export type StatsParm = {
  startDate?: string
  endDate?: string
  month?: string
  year?: string
  contractType?: number
  billingType?: number
  lawyerId?: number
}
