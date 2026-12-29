package com.ychs.web.contract.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ychs.utils.ResultUtils;
import com.ychs.utils.ResultVo;
import com.ychs.web.contract.entity.ContractStatsParam;
import com.ychs.web.contract.entity.InvoiceDetailVO;
import com.ychs.web.contract.entity.InvoiceMonthlyRecord;
import com.ychs.web.contract.mapper.InvoiceMonthlyRecordMapper;
import com.ychs.web.contract.service.InvoiceMonthlyRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class InvoiceMonthlyRecordServiceImpl
        extends ServiceImpl<InvoiceMonthlyRecordMapper, InvoiceMonthlyRecord>
        implements InvoiceMonthlyRecordService {

    @Autowired
    private InvoiceMonthlyRecordMapper invoiceMonthlyRecordMapper;

    @Override
    public ResultVo saveRecord(InvoiceMonthlyRecord record) {
        if (record.getLawyerId() == null) {
            return ResultUtils.error("请选择律师");
        }
        if (record.getBillMonth() == null || record.getBillMonth().isEmpty()) {
            return ResultUtils.error("请填写月份");
        }
        record.setInvoiceAmount(record.getInvoiceAmount() == null ? BigDecimal.ZERO : record.getInvoiceAmount());
        InvoiceMonthlyRecord exist = invoiceMonthlyRecordMapper.selectOne(
                new LambdaQueryWrapper<InvoiceMonthlyRecord>()
                        .eq(InvoiceMonthlyRecord::getLawyerId, record.getLawyerId())
                        .eq(InvoiceMonthlyRecord::getBillMonth, record.getBillMonth())
                        .eq(InvoiceMonthlyRecord::getDelFlag, (byte) 0));
        if (exist != null) {
            exist.setInvoiceAmount(record.getInvoiceAmount());
            exist.setRemark(record.getRemark());
            exist.setUpdateTime(new Date());
            invoiceMonthlyRecordMapper.updateById(exist);
            return ResultUtils.success("发票记录更新成功");
        }
        record.setDelFlag((byte) 0);
        record.setCreateTime(new Date());
        invoiceMonthlyRecordMapper.insert(record);
        return ResultUtils.success("发票记录保存成功");
    }

    @Override
    public List<InvoiceDetailVO> invoiceDetailStats(ContractStatsParam param) {
        return invoiceMonthlyRecordMapper.invoiceDetailStats(param);
    }
}