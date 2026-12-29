package com.ychs.web.contract.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ychs.utils.ResultVo;
import com.ychs.web.contract.entity.ContractStatsParam;
import com.ychs.web.contract.entity.InvoiceDetailVO;
import com.ychs.web.contract.entity.InvoiceMonthlyRecord;

import java.util.List;

public interface InvoiceMonthlyRecordService extends IService<InvoiceMonthlyRecord> {

    /** 发票月度录入(律师+月份唯一, 存在则更新) */
    ResultVo saveRecord(InvoiceMonthlyRecord record);

    /** 发票明细统计 */
    List<InvoiceDetailVO> invoiceDetailStats(ContractStatsParam param);
}