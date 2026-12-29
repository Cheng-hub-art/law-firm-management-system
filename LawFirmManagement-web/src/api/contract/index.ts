import http from '@/http/index.ts'
import type {
  Contract,
  ContractListParm,
  ContractDirectorParm,
  ContractChangeRecord,
  InvoiceMonthlyRecord,
  StatsParm
} from '@/api/contract/ContractModel.ts'

// 合同领用登记
export const addContractApi = (data: Contract) => http.post('/api/contract', data)

// 主任填写蓝色字段
export const directorFillApi = (id: number, data: ContractDirectorParm) =>
  http.put(`/api/contract/director/${id}`, data)

// 合同变更(追加/退费+情况说明)
export const changeContractApi = (id: number, data: ContractChangeRecord) =>
  http.post(`/api/contract/${id}/change`, data)

// 合同解除(fileUrl: 解除合同附件)
export const terminateContractApi = (id: number, fileUrl: string) =>
  http.post(`/api/contract/${id}/terminate?fileUrl=${encodeURIComponent(fileUrl || '')}`)

// 合同收回(pdfUrl: 收回合同PDF)
export const returnContractApi = (id: number, pdfUrl: string) =>
  http.post(`/api/contract/${id}/return?pdfUrl=${encodeURIComponent(pdfUrl || '')}`)

// 合同列表
export const getContractListApi = (params: ContractListParm) => http.get('/api/contract/list', params)

// 合同详情(含变更历史)
export const getContractDetailApi = (id: number) => http.get(`/api/contract/${id}`)

// 删除合同(软删除)
export const deleteContractApi = (id: number) => http.delete(`/api/contract/${id}`)

// 发票月度录入(同律师同月覆盖更新)
export const saveInvoiceRecordApi = (data: InvoiceMonthlyRecord) => http.post('/api/contract/invoice-record', data)

// 管理费统计-按案件类型
export const manageFeeByTypeApi = (params: StatsParm) => http.get('/api/contract/stats/manageFeeByType', params)

// 管理费统计-按律师
export const manageFeeByLawyerApi = (params: StatsParm) => http.get('/api/contract/stats/manageFeeByLawyer', params)

// 收案汇总统计
export const caseSummaryApi = (params: StatsParm) => http.get('/api/contract/stats/caseSummary', params)

// 发票明细统计(带合计行)
export const invoiceDetailApi = (params: StatsParm) => http.get('/api/contract/stats/invoiceDetail', params)

// 律师个人归集统计
export const collectStatsApi = (params: StatsParm) => http.get('/api/contract/stats/collect', params)
