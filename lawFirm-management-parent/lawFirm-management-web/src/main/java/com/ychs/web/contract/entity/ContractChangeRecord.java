package com.ychs.web.contract.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("contract_change_record")
public class ContractChangeRecord {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /** 合同ID */
    private Long contractId;
    /** 1追加律师费 2退律师费 */
    private Integer changeType;
    /** 律师费变更金额(正数) */
    private BigDecimal changeAmount;
    /** 管理费变更金额(正数) */
    private BigDecimal manageFeeChange;
    /** 情况说明 */
    private String situationDesc;
    /** 情况说明附件 */
    private String situationFileUrl;
    private Long createBy;
    private Date createTime;
    /** 删除标识 0正常 1删除 */
    private Byte delFlag;
}