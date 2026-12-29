package com.ychs.web.onboarding.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ychs.utils.ResultVo;
import com.ychs.web.onboarding.entity.OnboardingApplication;
import com.ychs.web.onboarding.entity.OnboardingMaterial;

/**
 * <p>
 * 入所申请表 服务类
 * </p>
 *
 * @author yucheng
 * @since 2026-08-18
 */
public interface OnboardingApplicationService extends IService<OnboardingApplication> {

    /** 新增申请(草稿) */
    ResultVo addApplication(OnboardingApplication application);

    /** 修改申请(仅草稿/已驳回) */
    ResultVo updateApplication(Long id, OnboardingApplication application);

    /** 提交审核 */
    ResultVo submit(Long id);

    /** 详情(含材料列表) */
    ResultVo getDetail(Long id);

    /** 上传材料 */
    ResultVo addMaterial(Long applicationId, OnboardingMaterial material);

    /** 删除材料 */
    ResultVo removeMaterial(Long applicationId, Long materialId);

    /** 分页查询申请列表 */
    Page<OnboardingApplication> getApplicationPage(Page<OnboardingApplication> page,
                                                   Integer status, String name, String idCard);
}
