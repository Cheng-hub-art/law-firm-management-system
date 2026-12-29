package com.ychs.web.onboarding.service;

import com.ychs.utils.ResultVo;
import com.ychs.web.onboarding.entity.OnboardingAuditParm;

public interface OnboardingAuditService {

    /** 审核: 1通过(自动转档) 2驳回 */
    ResultVo audit(Long id, OnboardingAuditParm parm);
}