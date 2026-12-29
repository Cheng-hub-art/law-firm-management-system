package com.ychs.web.contract.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/** 合同列表VO(带律师姓名) */
@Data
@EqualsAndHashCode(callSuper = true)
public class ContractVO extends Contract {
    private String lawyerName;
}