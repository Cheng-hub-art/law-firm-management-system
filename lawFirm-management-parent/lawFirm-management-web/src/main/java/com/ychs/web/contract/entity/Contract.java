package com.ychs.web.contract.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("contract")
public class Contract {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /** 合同号 */
    private String contractNo;
    /** 领用日期 */
    private Date contractDate;
    /** 经办律师ID */
    private Long lawyerId;
    /** 合同是否交回 0否 1是 */
    private Byte isReturned;
    /** 交回日期 */
    private Date returnDate;
    /** 委托人 */
    private String clientName;
    /** 委托人电话 */
    private String clientPhone;
    /** 案件类型 1民事 2刑事 3行政 4法援 5仲裁 6法律顾问 7专项法律服务 8刑事附带民事 */
    private Integer contractType;
    /** 案由 */
    private String caseCause;
    /** 收费方式 1开发票 2开收据 */
    private Integer billingType;
    /** 合同/收据金额 */
    private BigDecimal contractAmount;
    /** 管理费(开发票填0) */
    private BigDecimal manageFee;
    /** 收案金额(开发票填0) */
    private BigDecimal caseAmount;
    /** 缴费时间(可能滞后) */
    private Date payTime;
    /** 备注(主任填写) */
    private String remark;
    /** 主任是否已填写 0否 1是 */
    private Byte directorFilled;
    /** 状态 0待主任填写 1履行中 2已变更 3已解除 */
    private Integer status;
    /** 解除合同附件 */
    private String terminateFileUrl;
    private Date terminateTime;
    /** 收回合同PDF */
    private String returnPdfUrl;
    private Date returnTime;
    private Long createBy;
    private Date createTime;
    private Date updateTime;
    /** 删除标识 0正常 1删除 */
    private Byte delFlag;
}