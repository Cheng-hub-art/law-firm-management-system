package com.ychs.web.onboarding.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ychs.utils.ResultUtils;
import com.ychs.utils.ResultVo;
import com.ychs.web.onboarding.entity.OnboardingApplication;
import com.ychs.web.onboarding.entity.OnboardingApplicationVO;
import com.ychs.web.onboarding.entity.OnboardingMaterial;
import com.ychs.web.onboarding.mapper.OnboardingApplicationMapper;
import com.ychs.web.onboarding.mapper.OnboardingMaterialMapper;
import com.ychs.web.onboarding.service.OnboardingApplicationService;
import com.ychs.web.sys_user.entity.SysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

@Service
public class OnboardingApplicationServiceImpl
        extends ServiceImpl<OnboardingApplicationMapper, OnboardingApplication>
        implements OnboardingApplicationService {

    @Autowired
    private OnboardingApplicationMapper applicationMapper;
    @Autowired
    private OnboardingMaterialMapper materialMapper;

    @Override
    public ResultVo addApplication(OnboardingApplication application) {
        if (application.getName() == null || application.getName().trim().isEmpty()) {
            return ResultUtils.error("姓名不能为空");
        }
        application.setStatus(0);
        application.setDelFlag((byte) 0);
        application.setCreateBy(getCurrentUserId());
        application.setCreateTime(new Date());
        boolean save = applicationMapper.insert(application) > 0;
        if (save) {
            return ResultUtils.success("申请保存成功", application);
        }
        return ResultUtils.error("保存失败");
    }

    @Override
    public ResultVo updateApplication(Long id, OnboardingApplication application) {
        OnboardingApplication app = applicationMapper.selectById(id);
        if (app == null || app.getDelFlag() == 1) {
            return ResultUtils.error("申请不存在");
        }
        if (app.getStatus() == null || app.getStatus() == 1 || app.getStatus() == 2) {
            return ResultUtils.error("待审核或已通过的申请不可修改");
        }
        // 全局 update-strategy 为 not_empty, updateById 会忽略 null/空串, 导致清空字段失效
        // 编辑表单按整表覆盖处理, 用 UpdateWrapper 显式更新全部表单字段(含置空)
        LambdaUpdateWrapper<OnboardingApplication> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(OnboardingApplication::getId, id)
                .set(OnboardingApplication::getName, application.getName())
                .set(OnboardingApplication::getGender, application.getGender())
                .set(OnboardingApplication::getBirthDate, application.getBirthDate())
                .set(OnboardingApplication::getNation, application.getNation())
                .set(OnboardingApplication::getPoliticalStatus, application.getPoliticalStatus())
                .set(OnboardingApplication::getIdCard, application.getIdCard())
                .set(OnboardingApplication::getPhone, application.getPhone())
                .set(OnboardingApplication::getEmail, application.getEmail())
                .set(OnboardingApplication::getAddress, application.getAddress())
                .set(OnboardingApplication::getGraduateSchool, application.getGraduateSchool())
                .set(OnboardingApplication::getMajor, application.getMajor())
                .set(OnboardingApplication::getEducation, application.getEducation())
                .set(OnboardingApplication::getPracticeCertNo, application.getPracticeCertNo())
                .set(OnboardingApplication::getQualificationGetDate, application.getQualificationGetDate())
                .set(OnboardingApplication::getLawyerType, application.getLawyerType())
                .set(OnboardingApplication::getPartTimeCompany, application.getPartTimeCompany())
                .set(OnboardingApplication::getBusinessSpecialty, application.getBusinessSpecialty())
                .set(OnboardingApplication::getHireDate, application.getHireDate())
                .set(OnboardingApplication::getPhotoUrl, application.getPhotoUrl())
                .set(OnboardingApplication::getResumeUrl, application.getResumeUrl())
                .set(OnboardingApplication::getUpdateTime, new Date());
        boolean update = applicationMapper.update(null, wrapper) > 0;
        if (update) {
            return ResultUtils.success("修改成功");
        }
        return ResultUtils.error("修改失败");
    }

    @Override
    public ResultVo submit(Long id) {
        OnboardingApplication app = applicationMapper.selectById(id);
        if (app == null || app.getDelFlag() == 1) {
            return ResultUtils.error("申请不存在");
        }
        if (app.getStatus() == null || (app.getStatus() != 0 && app.getStatus() != 3)) {
            return ResultUtils.error("当前状态不可提交");
        }
        LambdaUpdateWrapper<OnboardingApplication> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(OnboardingApplication::getId, id)
                .set(OnboardingApplication::getStatus, 1)
                .set(OnboardingApplication::getAuditComment, null)
                .set(OnboardingApplication::getUpdateTime, new Date());
        applicationMapper.update(null, wrapper);
        return ResultUtils.success("提交成功, 等待主任审核");
    }

    @Override
    public ResultVo getDetail(Long id) {
        OnboardingApplication app = applicationMapper.selectById(id);
        if (app == null || app.getDelFlag() == 1) {
            return ResultUtils.error("申请不存在");
        }
        List<OnboardingMaterial> materials = materialMapper.selectList(
                new LambdaQueryWrapper<OnboardingMaterial>()
                        .eq(OnboardingMaterial::getApplicationId, id)
                        .eq(OnboardingMaterial::getDelFlag, (byte) 0)
                        .orderByAsc(OnboardingMaterial::getId));
        OnboardingApplicationVO vo = new OnboardingApplicationVO();
        vo.setApplication(app);
        vo.setMaterialList(materials);
        return ResultUtils.success("查询成功", vo);
    }

    @Override
    public ResultVo addMaterial(Long applicationId, OnboardingMaterial material) {
        OnboardingApplication app = applicationMapper.selectById(applicationId);
        if (app == null || app.getDelFlag() == 1) {
            return ResultUtils.error("申请不存在");
        }
        if (app.getStatus() == null || app.getStatus() == 1 || app.getStatus() == 2) {
            return ResultUtils.error("待审核或已通过的申请不可添加材料");
        }
        if (material.getMaterialType() == null) {
            return ResultUtils.error("请选择材料类型");
        }
        if (material.getFileUrl() == null || material.getFileUrl().trim().isEmpty()) {
            return ResultUtils.error("请上传材料附件");
        }
        material.setId(null);
        material.setApplicationId(applicationId);
        material.setDelFlag((byte) 0);
        material.setCreateTime(new Date());
        materialMapper.insert(material);
        return ResultUtils.success("材料上传成功");
    }

    @Override
    public ResultVo removeMaterial(Long applicationId, Long materialId) {
        OnboardingApplication app = applicationMapper.selectById(applicationId);
        if (app == null || app.getDelFlag() == 1) {
            return ResultUtils.error("申请不存在");
        }
        if (app.getStatus() == null || app.getStatus() == 1 || app.getStatus() == 2) {
            return ResultUtils.error("待审核或已通过的申请不可删除材料");
        }
        OnboardingMaterial exist = materialMapper.selectById(materialId);
        if (exist == null || !applicationId.equals(exist.getApplicationId())) {
            return ResultUtils.error("材料不存在");
        }
        OnboardingMaterial update = new OnboardingMaterial();
        update.setId(materialId);
        update.setDelFlag((byte) 1);
        materialMapper.updateById(update);
        return ResultUtils.success("材料删除成功");
    }

    @Override
    public Page<OnboardingApplication> getApplicationPage(Page<OnboardingApplication> page,
                                                          Integer status, String name, String idCard) {
        LambdaQueryWrapper<OnboardingApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OnboardingApplication::getDelFlag, (byte) 0)
                .eq(status != null, OnboardingApplication::getStatus, status)
                .like(StringUtils.hasText(name), OnboardingApplication::getName, name)
                .like(StringUtils.hasText(idCard), OnboardingApplication::getIdCard, idCard)
                .orderByDesc(OnboardingApplication::getCreateTime);
        return applicationMapper.selectPage(page, wrapper);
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
