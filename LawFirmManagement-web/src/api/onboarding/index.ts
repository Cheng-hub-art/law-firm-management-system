import http from '@/http/index.ts'
import type { OnboardingApplication, OnboardingMaterial, OnboardingListParm } from '@/api/onboarding/OnboardingModel.ts'

// ========== 入所申请（申请人端） ==========
// 新增申请（保存即草稿）
export const addApplicationApi = (data: OnboardingApplication) => http.post('/api/onboarding/application', data)
// 修改申请（仅草稿/已驳回可改）
export const editApplicationApi = (id: string, data: OnboardingApplication) => http.put(`/api/onboarding/application/${id}`, data)
// 提交审核
export const submitApplicationApi = (id: string) => http.post(`/api/onboarding/application/${id}/submit`)
// 申请列表
export const getApplicationListApi = (params: OnboardingListParm) => http.get('/api/onboarding/application/list', params)
// 申请详情
export const getApplicationDetailApi = (id: string) => http.get(`/api/onboarding/application/${id}`)
// 上传材料
export const uploadMaterialApi = (id: string, data: OnboardingMaterial) => http.post(`/api/onboarding/application/${id}/material`, data)
// 删除材料
export const delMaterialApi = (id: string, materialId: number) => http.delete(`/api/onboarding/application/${id}/material/${materialId}`)

// ========== 申请审核（主任端） ==========
// 审核列表
export const getAuditListApi = (params: OnboardingListParm) => http.get('/api/onboarding/audit/list', params)
// 审核详情
export const getAuditDetailApi = (id: string) => http.get(`/api/onboarding/audit/${id}`)
// 审核操作（1通过 2驳回）
export const auditApi = (id: string, data: { auditResult: number; auditComment: string }) => http.post(`/api/onboarding/audit/${id}`, data)
