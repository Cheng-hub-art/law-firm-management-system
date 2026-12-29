import http from '@/http/index.ts'
import type { AttachmentListParm } from '@/api/attachment/AttachmentModel.ts'

// 上传附件（FormData 提交，http.upload 已封装 multipart/form-data 并自动携带token）
export const uploadAttachmentApi = (formData: FormData) => {
  return http.upload('/api/attachment/upload', formData)
}

// 附件列表（分页 + 条件筛选）
export const getAttachmentListApi = (params: AttachmentListParm) => {
  return http.get('/api/attachment/list', params)
}

// 删除附件（记录+文件同时删除）
export const deleteAttachmentApi = (id: string) => {
  return http.delete(`/api/attachment/${id}`)
}
// 下载附件（blob流，axios自动携带token）
export const downloadAttachmentApi = (id: string) => {
  return http.download(`/api/attachment/download/${id}`)
}

// 注意：下载接口不走 axios，页面里用 window.open 触发浏览器直接下载
