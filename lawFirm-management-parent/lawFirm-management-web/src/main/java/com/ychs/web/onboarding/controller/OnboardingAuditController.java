package com.ychs.web.onboarding.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ychs.utils.ResultUtils;
import com.ychs.utils.ResultVo;
import com.ychs.web.onboarding.entity.OnboardingApplication;
import com.ychs.web.onboarding.entity.OnboardingAuditParm;
import com.ychs.web.onboarding.service.OnboardingApplicationService;
import com.ychs.web.onboarding.service.OnboardingAuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 申请审核(主任端)
 */
@RestController
@RequestMapping("/api/onboarding/audit")
public class OnboardingAuditController {

    @Autowired
    private OnboardingApplicationService applicationService;
    @Autowired
    private OnboardingAuditService auditService;

    /** 审核列表: status 1待审核 2已通过 3已驳回, 不传查全部 */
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

    /** 审核详情: 申请单+材料列表 */
    @GetMapping("/{id}")
    public ResultVo detail(@PathVariable Long id) {
        return applicationService.getDetail(id);
    }

    /** 审核: auditResult 1通过 2驳回 */
    @PostMapping("/{id}")
    public ResultVo audit(@PathVariable Long id, @RequestBody OnboardingAuditParm parm) {
        return auditService.audit(id, parm);
    }
}