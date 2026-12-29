// 附件实体类型
export type Attachment = {
  id: string;
  // 原始文件名
  fileName: string;
  // 附件类型：1合同模板 2解除合同 3情况说明 4其他
  attachmentType: number;
  // 文件大小（单位以后端返回为准）
  fileSize?: number;
  // 下载次数
  downloadCount?: number;
  // 存储地址
  fileUrl?: string;
  // 备注
  remark?: string;
  // 上传时间
  createTime?: string;
};

// 列表查询参数
export type AttachmentListParm = {
  pageNum: number;
  pageSize: number;
  fileName?: string;
  attachmentType?: number | string;
  total?: number;
};
