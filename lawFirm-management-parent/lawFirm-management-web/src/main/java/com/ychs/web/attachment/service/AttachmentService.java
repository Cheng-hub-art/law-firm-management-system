package com.ychs.web.attachment.service;

import com.ychs.web.attachment.entity.Attachment;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 附件表 服务类
 * </p>
 *
 * @author yucheng
 * @since 2026-08-18
 */
public interface AttachmentService extends IService<Attachment> {
    /** 下载次数+1 */
    void increaseDownloadCount(Long id);
}
