package com.ychs.web.contract.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ychs.web.contract.entity.Contract;
import com.ychs.web.contract.entity.ContractStatsParam;
import com.ychs.web.contract.entity.ContractVO;
import com.ychs.web.contract.entity.StatsRowVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ContractMapper extends BaseMapper<Contract> {

    /** 合同列表(带律师姓名, 分页) */
    Page<ContractVO> getContractList(Page<ContractVO> page, @Param("param") ContractStatsParam param);

    /** 管理费统计-按案件类型按月 */
    List<StatsRowVO> manageFeeByType(@Param("param") ContractStatsParam param);

    /** 管理费统计-按律师按月 */
    List<StatsRowVO> manageFeeByLawyer(@Param("param") ContractStatsParam param);

    /** 收案汇总统计(全量/不开票, 按案件类型按月) */
    List<StatsRowVO> caseSummary(@Param("param") ContractStatsParam param);

    /** 律师个人归集统计(按时间段, 按律师+案件类型) */
    List<StatsRowVO> collectStats(@Param("param") ContractStatsParam param);
}