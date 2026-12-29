package com.ychs.web.onboarding.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ychs.utils.ResultUtils;
import com.ychs.utils.ResultVo;
import com.ychs.web.onboarding.entity.OnboardingApplication;
import com.ychs.web.onboarding.entity.OnboardingMaterial;
import com.ychs.web.onboarding.service.OnboardingApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 入所申请表 前端控制器
 * </p>
 *
 * @author yucheng
 * @since 2026-08-18
 */
/**
 * 入所申请(申请人端)
 */
@RestController
@RequestMapping("/api/onboarding/application")
public class OnboardingApplicationController {

    @Autowired
    private OnboardingApplicationService applicationService;

    /** 新增申请(草稿) */
    @PostMapping
    public ResultVo add(@RequestBody OnboardingApplication application) {
        return applicationService.addApplication(application);
    }

    /** 修改申请(仅草稿/已驳回) */
    @PutMapping("/{id}")
    public ResultVo update(@PathVariable Long id, @RequestBody OnboardingApplication application) {
        return applicationService.updateApplication(id, application);
    }

    /** 提交审核 */
    @PostMapping("/{id}/submit")
    public ResultVo submit(@PathVariable Long id) {
        return applicationService.submit(id);
    }

    /** 申请列表(可按状态/姓名/身份证筛选) */
    @GetMapping("/list")
    public ResultVo list(@RequestParam(value = "pageNum", defaultValue = "1") long pageNum,
                         @RequestParam(value = "pageSize", defaultValue = "10") long pageSize,
                         @RequestParam(value = "status", required = false) Integer status,
                         @RequestParam(value = "name", required = false) String name,
                         @RequestParam(value = "idCard", required = false) String idCard) {
        Page<OnboardingApplication> page = applicationService.getApplicationPage(
                new Page<>(pageNum, pageSize), status, name, idCard);
        return ResultUtils.success("查询成功", page);
    }

    /** 详情(含材料列表) */
    @GetMapping("/{id}")
    public ResultVo detail(@PathVariable Long id) {
        return applicationService.getDetail(id);
    }

    /** 上传材料 */
    @PostMapping("/{id}/material")
    public ResultVo addMaterial(@PathVariable Long id, @RequestBody OnboardingMaterial material) {
        return applicationService.addMaterial(id, material);
    }

    /** 删除材料 */
    @DeleteMapping("/{id}/material/{materialId}")
    public ResultVo removeMaterial(@PathVariable Long id, @PathVariable Long materialId) {
        return applicationService.removeMaterial(id, materialId);
    }
}
