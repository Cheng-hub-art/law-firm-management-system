import http from '@/http/index.ts'
import {
  type Lawyer,
  type LawyerParam,
  type LawyerSocialPost,
  type LawyerCertificate,
  type LawyerPaper,
  type LawyerLegalConsult
} from '@/api/lawyer/lawyer.ts'


// 新增
export const addApi = (lawyer:Lawyer)=>{
  return http.post('/api/lawyer',lawyer);
}

// 修改
export const editApi = (lawyer:Lawyer) => {
  return http.put('/api/lawyer',lawyer);
}

// 删除
export const deleteApi = (id:number)=>{
  return http.delete(`/api/lawyer/${id}`);
}
// 查询列表// 律师主信息
export const getListApi = (searchParam:LawyerParam) => {
  return http.get('/api/lawyer/getList',searchParam)
}

// 查询详情
export const getLawyerDetailApi = (lawyerId: string) => http.get(`/api/lawyer/detail/${lawyerId}`);

// 社会职务
export const addSocialPostApi = (data: LawyerSocialPost) => http.post('/api/lawyer/socialPost', data);
export const editSocialPostApi = (data: LawyerSocialPost) => http.put('/api/lawyer/socialPost', data);
export const delSocialPostApi = (id: number) => http.delete(`/api/lawyer/socialPost/${id}`);

// 证书
export const addCertApi = (data: LawyerCertificate) => http.post('/api/lawyer/certificate', data);
export const editCertApi = (data: LawyerCertificate) => http.put('/api/lawyer/certificate', data);
export const delCertApi = (id: number) => http.delete(`/api/lawyer/certificate/${id}`);

// 论文
export const addPaperApi = (data: LawyerPaper) => http.post('/api/lawyer/paper', data);
export const editPaperApi = (data: LawyerPaper) => http.put('/api/lawyer/paper', data);
export const delPaperApi = (id: number) => http.delete(`/api/lawyer/paper/${id}`);

// 法律顾问
export const addConsultApi = (data: LawyerLegalConsult) => http.post('/api/lawyer/legalConsult', data);
export const editConsultApi = (data: LawyerLegalConsult) => http.put('/api/lawyer/legalConsult', data);
export const delConsultApi = (id: number) => http.delete(`/api/lawyer/legalConsult/${id}`);



