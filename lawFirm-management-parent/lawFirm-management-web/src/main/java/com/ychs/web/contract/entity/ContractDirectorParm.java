package com.ychs.web.contract.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/** 主任填写蓝色字段参数 */
@Data
public class ContractDirectorParm {
    private BigDecimal manageFee;
    private BigDecimal caseAmount;
    private Date payTime;
    private String remark;
}