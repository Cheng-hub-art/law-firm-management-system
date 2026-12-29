import http from '@/http/index.ts'
import type {TransferRecord} from "@/api/lawyer/lawyer.ts";
// 根据律师ID/姓名/身份证号查询转所记录列
export const getTransferListApi = (params: { lawyerId?: string;name?: string;idCard?: string }) => {
  return http.get('/api/lawyer/transfer/list', params)
}
//新增转所记录
export const addTransferApi = (data: TransferRecord) => http.post('/api/lawyer/transfer', data)
//编辑转所记录
export const editTransferApi = (data: TransferRecord) => http.put('/api/lawyer/transfer', data)
//删除
export const delTransferApi = (id: string) => http.delete(`/api/lawyer/transfer/${id}`)
//审批通过
export const confirmTransferApi = (recordId: string) => http.put(`/api/lawyer/transfer/audit/${recordId}`)
