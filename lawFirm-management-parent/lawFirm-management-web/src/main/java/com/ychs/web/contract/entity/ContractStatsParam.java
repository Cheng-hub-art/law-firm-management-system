package com.ychs.web.contract.entity;

import lombok.Data;

/** 合同列表筛选 + 统计查询通用参数 */
@Data
public class ContractStatsParam {
    private String startDate;      // 时间段起 yyyy-MM-dd
    private String endDate;        // 时间段止 yyyy-MM-dd
    private String month;          // 单月 yyyy-MM(发票明细用)
    private String year;           // 年度 yyyy(发票明细用)
    private Integer contractType;  // 案件类型
    private Integer billingType;   // 收费方式 0全部 1发票 2收据
    private Long lawyerId;         // 律师ID
    private String contractNo;     // 合同号(列表筛选)
    private String clientName;     // 委托人(列表筛选)
    private Integer status;        // 状态(列表筛选)
}