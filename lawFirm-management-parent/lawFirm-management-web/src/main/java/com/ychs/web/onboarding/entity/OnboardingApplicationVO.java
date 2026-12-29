package com.ychs.web.onboarding.entity;

import lombok.Data;

import java.util.List;

/**
 * 入所申请详情VO: 申请单 + 材料列表
 */
@Data
public class OnboardingApplicationVO {
    private OnboardingApplication application;
    private List<OnboardingMaterial> materialList;
}