package com.ychs.web.lawyer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("lawyer_transfer_record")
public class LawyerTransferRecord {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 律师id
     */
    private Long lawyerId;

    /**
     * 调转类型 1档案调转 2转所
     */
    private Integer transferType;

    /**
     * 原单位
     */
    private String oldOrg;

    /**
     * 新单位
     */
    private String newOrg;

    /**
     * 调转日期
     */
    private Date transferDate;

    /**
     * 审批文件url
     */
    private String approvalFileUrl;

    /**
     * 审批状态 0待确认 1已确认
     */
    private Integer status;

    /**
     * 调转说明
     */
    private String transferDesc;

    private Date createTime;

    private Date updateTime;

    /**
     * 删除标识 0正常 1删除
     */
    private Byte delFlag;

}