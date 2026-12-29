package com.ychs.web.attachment.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.ychs.web.attachment.entity.Attachment;
import com.ychs.web.attachment.mapper.AttachmentMapper;
import com.ychs.web.attachment.service.AttachmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 附件表 服务实现类
 * </p>
 *
 * @author yucheng
 * @since 2026-08-18
 */
@Service
public class AttachmentServiceImpl extends ServiceImpl<AttachmentMapper, Attachment> implements AttachmentService {

    /**
     * 下载次数+1
     *
     * @param id
     */
    @Override
    public void increaseDownloadCount(Long id) {
        UpdateWrapper<Attachment> wrapper = new UpdateWrapper<>();
        wrapper.eq("id", id).setSql("download_count = download_count + 1");
        update(wrapper);
    }
}
