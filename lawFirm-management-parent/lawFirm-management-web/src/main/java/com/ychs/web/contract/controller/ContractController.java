package com.ychs.web.contract.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ychs.utils.ResultUtils;
import com.ychs.utils.ResultVo;
import com.ychs.web.contract.entity.*;
import com.ychs.web.contract.service.ContractService;
import com.ychs.web.contract.service.InvoiceMonthlyRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 合同管理
 */
@RestController
@RequestMapping("/api/contract")
public class ContractController {

    @Autowired
    private ContractService contractService;
    @Autowired
    private InvoiceMonthlyRecordService invoiceMonthlyRecordService;

    /** 合同领用登记 */
    @PostMapping
    public ResultVo add(@RequestBody Contract contract) {
        return contractService.addContract(contract);
    }

    /** 主任填写蓝色字段 */
    @PutMapping("/director/{id}")
    public ResultVo directorFill(@PathVariable Long id, @RequestBody ContractDirectorParm parm) {
        return contractService.directorFill(id, parm);
    }

    /** 合同变更(追加/退费+情况说明) */
    @PostMapping("/{id}/change")
    public ResultVo change(@PathVariable Long id, @RequestBody ContractChangeRecord record) {
        record.setContractId(id);
        return contractService.applyChange(record);
    }

    /** 合同解除(上传解除合同) */
    @PostMapping("/{id}/terminate")
    public ResultVo terminate(@PathVariable Long id, @RequestParam(value = "fileUrl", required = false) String fileUrl) {
        return contractService.terminate(id, fileUrl);
    }

    /** 合同收回(上传合同PDF) */
    @PostMapping("/{id}/return")
    public ResultVo returnContract(@PathVariable Long id, @RequestParam(value = "pdfUrl", required = false) String pdfUrl) {
        return contractService.returnContract(id, pdfUrl);
    }

    /** 合同列表 */
    @GetMapping("/list")
    public ResultVo list(@RequestParam(value = "pageNum", defaultValue = "1") long pageNum,
                         @RequestParam(value = "pageSize", defaultValue = "10") long pageSize,
                         ContractStatsParam param) {
        Page<ContractVO> page = contractService.getContractPage(new Page<>(pageNum, pageSize), param);
        return ResultUtils.success("查询成功", page);
    }

    /** 合同详情(含变更历史) */
    @GetMapping("/{id}")
    public ResultVo detail(@PathVariable Long id) {
        return contractService.getDetail(id);
    }

    /** 删除合同(软删除) */
    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable Long id) {
        Contract update = new Contract();
        update.setId(id);
        update.setDelFlag((byte) 1);
        update.setUpdateTime(new java.util.Date());
        contractService.updateById(update);
        return ResultUtils.success("删除成功");
    }

    /** 发票月度录入(upsert) */
    @PostMapping("/invoice-record")
    public ResultVo saveInvoiceRecord(@RequestBody InvoiceMonthlyRecord record) {
        return invoiceMonthlyRecordService.saveRecord(record);
    }

    // ================= 统计 =================

    /** 管理费统计-按案件类型按月 */
    @GetMapping("/stats/manageFeeByType")
    public ResultVo manageFeeByType(ContractStatsParam param) {
        return ResultUtils.success("查询成功", contractService.manageFeeByType(param));
    }

    /** 管理费统计-按律师按月 */
    @GetMapping("/stats/manageFeeByLawyer")
    public ResultVo manageFeeByLawyer(ContractStatsParam param) {
        return ResultUtils.success("查询成功", contractService.manageFeeByLawyer(param));
    }

    /** 收案汇总统计(billingType: 0全部 1发票 2不开票) */
    @GetMapping("/stats/caseSummary")
    public ResultVo caseSummary(ContractStatsParam param) {
        return ResultUtils.success("查询成功", contractService.caseSummary(param));
    }

    /** 发票明细统计(按月按律师, 带合计行) */
    @GetMapping("/stats/invoiceDetail")
    public ResultVo invoiceDetail(ContractStatsParam param) {
        return ResultUtils.success("查询成功", invoiceMonthlyRecordService.invoiceDetailStats(param));
    }

    /** 律师个人归集统计(按时间段, 律师+案件类型) */
    @GetMapping("/stats/collect")
    public ResultVo collect(ContractStatsParam param) {
        return ResultUtils.success("查询成功", contractService.collectStats(param));
    }
}