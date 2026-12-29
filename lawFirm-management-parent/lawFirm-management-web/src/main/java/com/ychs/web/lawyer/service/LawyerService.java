package com.ychs.web.lawyer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ychs.web.lawyer.entity.Lawyer;
import com.ychs.web.lawyer.entity.LawyerDetailVO;

/**
 * <p>
 * 律师基础信息主表 服务类
 * </p>
 *
 * @author shengyuee
 * @since 2026-08-12
 */
public interface LawyerService extends IService<Lawyer> {
    /**
     * 查询律师完整档案
     */
    LawyerDetailVO getFullLawyerDetail(Long lawyerId);
}
