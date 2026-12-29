package com.ychs.web.contract.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ychs.web.contract.entity.InvoiceDetailVO;
import com.ychs.web.contract.entity.InvoiceMonthlyRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface InvoiceMonthlyRecordMapper extends BaseMapper<InvoiceMonthlyRecord> {

    /** 发票明细统计(按月按律师, 带合计) */
    List<InvoiceDetailVO> invoiceDetailStats(@Param("param") com.ychs.web.contract.entity.ContractStatsParam param);
}