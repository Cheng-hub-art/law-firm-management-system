package com.ychs.web.contract.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("invoice_monthly_record")
public class InvoiceMonthlyRecord {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /** 律师ID */
    private Long lawyerId;
    /** 月份 yyyy-MM */
    private String billMonth;
    /** 当月开票金额 */
    private BigDecimal invoiceAmount;
    private String remark;
    private Long createBy;
    private Date createTime;
    private Date updateTime;
    /** 删除标识 0正常 1删除 */
    private Byte delFlag;
}