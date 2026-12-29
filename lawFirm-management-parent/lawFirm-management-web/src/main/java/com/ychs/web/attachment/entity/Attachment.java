package com.ychs.web.attachment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 附件表
 * </p>
 *
 * @author yucheng
 * @since 2026-08-18
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("attachment")
@Schema(name = "Attachment", description = "$!{table.comment}")
public class Attachment extends Model<Attachment> {

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "原文件名")
    @TableField("file_name")
    private String fileName;

    @Schema(description = "存储相对路径(相对uploadpath)")
    @TableField("file_path")
    private String filePath;

    @Schema(description = "文件大小(字节)")
    @TableField("file_size")
    private Long fileSize;

    @Schema(description = "扩展名")
    @TableField("file_ext")
    private String fileExt;

    @Schema(description = "附件类型 1合同模板 2解除合同 3情况说明 4其他")
    @TableField("attachment_type")
    private Integer attachmentType;

    @Schema(description = "备注")
    @TableField("remark")
    private String remark;

    @Schema(description = "下载次数")
    @TableField("download_count")
    private Integer downloadCount;

    @Schema(description = "上传人")
    @TableField("create_by")
    private Long createBy;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;

    @Schema(description = "0正常 1删除")
    @TableField("del_flag")
    private Byte delFlag;

    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
