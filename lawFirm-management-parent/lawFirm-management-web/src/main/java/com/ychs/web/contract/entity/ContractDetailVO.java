package com.ychs.web.contract.entity;

import lombok.Data;

import java.util.List;

/** 合同详情VO: 合同信息 + 变更历史 */
@Data
public class ContractDetailVO {
    private ContractVO contract;
    private List<ContractChangeRecord> changeList;
}