package com.ychs.web.onboarding.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ychs.utils.ResultUtils;
import com.ychs.utils.ResultVo;
import com.ychs.web.lawyer.entity.Lawyer;
import com.ychs.web.lawyer.entity.LawyerCertificate;
import com.ychs.web.lawyer.mapper.LawyerCertificateMapper;
import com.ychs.web.lawyer.mapper.LawyerMapper;
import com.ychs.web.onboarding.entity.OnboardingApplication;
import com.ychs.web.onboarding.entity.OnboardingAuditParm;
import com.ychs.web.onboarding.entity.OnboardingMaterial;
import com.ychs.web.onboarding.mapper.OnboardingApplicationMapper;
import com.ychs.web.onboarding.mapper.OnboardingMaterialMapper;
import com.ychs.web.onboarding.service.OnboardingAuditService;
import com.ychs.web.sys_user.entity.SysUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class OnboardingAuditServiceImpl implements OnboardingAuditService {

    @Autowired
    private OnboardingApplicationMapper applicationMapper;
    @Autowired
    private OnboardingMaterialMapper materialMapper;
    @Autowired
    private LawyerMapper lawyerMapper;
    @Autowired
    private LawyerCertificateMapper certificateMapper;

    /** 材料类型 -> 转档后的证件名称 */
    private static final Map<Integer, String> CERT_NAME_MAP = Map.of(
            1, "身份证", 2, "毕业证", 3, "学位证", 4, "法律职业资格证",
            5, "律师执业证", 6, "离职证明", 7, "无犯罪记录证明", 8, "体检报告", 9, "其他材料");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVo audit(Long id, OnboardingAuditParm parm) {
        if (parm == null || parm.getAuditResult() == null) {
            return ResultUtils.error("请选择通过或驳回");
        }
        OnboardingApplication app = applicationMapper.selectById(id);
        if (app == null || app.getDelFlag() == 1) {
            return ResultUtils.error("申请不存在");
        }
        if (app.getStatus() == null || app.getStatus() != 1) {
            return ResultUtils.error("该申请不是待审核状态");
        }
        Long auditBy = getCurrentUserId();
        // 驳回: 退回申请人修改
        if (parm.getAuditResult() == 2) {
            app.setStatus(3);
            app.setAuditBy(auditBy);
            app.setAuditTime(new Date());
            app.setAuditComment(parm.getAuditComment());
            app.setUpdateTime(new Date());
            applicationMapper.updateById(app);
            return ResultUtils.success("已驳回");
        }
        // 通过: 转档, 幂等校验防止重复建档
        if (app.getLawyerId() != null) {
            return ResultUtils.error("该申请已转档, 请勿重复审核");
        }
        // 1. 申请表 -> lawyer 档案主表(忽略流程字段)
        Lawyer lawyer = new Lawyer();
        BeanUtils.copyProperties(app, lawyer,
                "id", "status", "auditBy", "auditTime", "auditComment",
                "lawyerId", "createBy", "createTime", "updateTime", "delFlag");
        lawyer.setWorkStatus((byte) 1);
        lawyer.setSource((byte) 1);
        lawyer.setCreateTime(new Date());
        lawyer.setDelFlag((byte) 0);
        lawyerMapper.insert(lawyer);
        // 2. 材料明细 -> lawyer_certificate 证件表
        List<OnboardingMaterial> materials = materialMapper.selectList(
                new LambdaQueryWrapper<OnboardingMaterial>()
                        .eq(OnboardingMaterial::getApplicationId, id)
                        .eq(OnboardingMaterial::getDelFlag, (byte) 0));
        for (OnboardingMaterial material : materials) {
            LawyerCertificate cert = new LawyerCertificate();
            cert.setLawyerId(lawyer.getId());
            cert.setCertName(CERT_NAME_MAP.getOrDefault(material.getMaterialType(), "其他材料"));
            cert.setCertGetDate(material.getCertGetDate());
            cert.setFileUrl(material.getFileUrl());
            cert.setRemark(material.getRemark());
            cert.setCreateTime(new Date());
            cert.setDelFlag((byte) 0);
            certificateMapper.insert(cert);
        }
        // 3. 回填申请单
        app.setStatus(2);
        app.setLawyerId(lawyer.getId());
        app.setAuditBy(auditBy);
        app.setAuditTime(new Date());
        app.setAuditComment(parm.getAuditComment());
        app.setUpdateTime(new Date());
        applicationMapper.updateById(app);
        return ResultUtils.success("审核通过, 已生成律师档案");
    }

    /** 从登录上下文获取当前用户ID */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof SysUser sysUser) {
            return sysUser.getUserId();
        }
        return null;
    }
}