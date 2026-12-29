package com.ychs.web.contract.entity;

import lombok.Data;

import java.math.BigDecimal;

/** 通用统计行 */
@Data
public class StatsRowVO {
    private String month;
    private Integer contractType;
    private Long lawyerId;
    private String lawyerName;
    private BigDecimal amount;
    private Integer caseCount;
}