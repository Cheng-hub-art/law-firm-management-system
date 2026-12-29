package com.ychs.web.onboarding.entity;

import lombok.Data;

/**
 * 入所审核参数
 */
@Data
public class OnboardingAuditParm {
    /** 审核结果 1通过 2驳回 */
    private Integer auditResult;
    /** 审核意见(驳回时必填) */
    private String auditComment;
}