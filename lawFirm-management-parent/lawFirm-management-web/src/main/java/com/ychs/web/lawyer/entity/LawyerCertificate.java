package com.ychs.web.lawyer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("lawyer_certificate")
public class LawyerCertificate {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 律师id
     */
    private Long lawyerId;

    /**
     * 证书名称
     */
    private String certName;

    /**
     * 获取日期
     */
    private Date certGetDate;

    /**
     * 证书附件地址
     */
    private String fileUrl;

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