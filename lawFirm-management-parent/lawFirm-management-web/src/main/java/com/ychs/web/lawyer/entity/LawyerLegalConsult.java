package com.ychs.web.lawyer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("lawyer_legal_consult")
public class LawyerLegalConsult {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 律师id
     */
    private Long lawyerId;

    /**
     * 顾问单位名称
     */
    private String companyName;

    /**
     * 服务开始日期
     */
    private Date startDate;

    /**
     * 服务结束日期
     */
    private Date endDate;

    /**
     * 服务内容简述
     */
    private String serviceContent;

    /**
     * 合同附件url
     */
    private String contractUrl;

    /**
     * 备注
     */
    private String remark;

    private Date createTime;

    private Date updateTime;

    /**
     * 删除标识 0正常 1删除
     */
    private Byte delFlag;

}