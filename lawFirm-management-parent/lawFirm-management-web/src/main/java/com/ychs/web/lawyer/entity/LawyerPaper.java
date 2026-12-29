package com.ychs.web.lawyer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("lawyer_paper")
public class LawyerPaper {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 律师id
     */
    private Long lawyerId;

    /**
     * 论文标题
     */
    private String paperTitle;

    /**
     * 发表日期
     */
    private Date publishDate;

    /**
     * 期刊名称
     */
    private String periodical;

    /**
     * 出版社
     */
    private String publisher;

    /**
     * 论文附件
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