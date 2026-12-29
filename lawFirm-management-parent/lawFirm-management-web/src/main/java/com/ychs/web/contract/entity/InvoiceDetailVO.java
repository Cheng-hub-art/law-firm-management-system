package com.ychs.web.contract.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 发票明细行
 * ROLLUP合计规则: month为空=律师个人年度累计, lawyerId为空=全所当月合计
 */
@Data
public class InvoiceDetailVO {
    private String month;
    private Long lawyerId;
    private String lawyerName;
    private BigDecimal invoiceAmount;
}