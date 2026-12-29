package com.ychs.web.lawyer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("lawyer_social_post")
public class LawyerSocialPost {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 律师id
     */
    private Long lawyerId;

    /**
     * 职务名称
     */
    private String postName;

    /**
     * 任职单位
     */
    private String orgName;

    /**
     * 开始时间
     */
    private Date startDate;

    /**
     * 结束时间
     */
    private Date endDate;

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