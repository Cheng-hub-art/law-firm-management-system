package com.ychs.web.contract.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ychs.utils.ResultVo;
import com.ychs.web.contract.entity.*;

import java.util.List;

public interface ContractService extends IService<Contract> {

    /** 合同领用登记(律师填基础字段) */
    ResultVo addContract(Contract contract);

    /** 主任填写蓝色字段 */
    ResultVo directorFill(Long id, ContractDirectorParm parm);

    /** 合同变更(追加/退费, 留痕) */
    ResultVo applyChange(ContractChangeRecord record);

    /** 合同解除(金额置0) */
    ResultVo terminate(Long id, String fileUrl);

    /** 合同收回(上传PDF) */
    ResultVo returnContract(Long id, String pdfUrl);

    /** 合同详情(含变更历史) */
    ResultVo getDetail(Long id);

    /** 合同列表(分页) */
    Page<ContractVO> getContractPage(Page<ContractVO> page, ContractStatsParam param);

    /** 管理费统计-按案件类型按月 */
    List<StatsRowVO> manageFeeByType(ContractStatsParam param);

    /** 管理费统计-按律师按月 */
    List<StatsRowVO> manageFeeByLawyer(ContractStatsParam param);

    /** 收案汇总统计 */
    List<StatsRowVO> caseSummary(ContractStatsParam param);

    /** 律师个人归集统计 */
    List<StatsRowVO> collectStats(ContractStatsParam param);
}