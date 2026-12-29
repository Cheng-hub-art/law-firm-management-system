package com.ychs.web.onboarding.entity;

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
 * 入所申请材料明细
 * </p>
 *
 * @author yucheng
 * @since 2026-08-18
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("onboarding_material")
@Schema(name = "OnboardingMaterial", description = "$!{table.comment}")
public class OnboardingMaterial extends Model<OnboardingMaterial> {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "申请ID")
    @TableField("application_id")
    private Long applicationId;

    @Schema(description = "材料类型 1身份证 2毕业证 3学位证 4法律职业资格证 5律师执业证 6离职证明 7无犯罪记录证明 8体检报告 9其他")
    @TableField("material_type")
    private Byte materialType;

    @Schema(description = "附件地址")
    @TableField("file_url")
    private String fileUrl;

    @Schema(description = "证件取得日期")
    @TableField("cert_get_date")
    private Date certGetDate;

    @Schema(description = "备注")
    @TableField("remark")
    private String remark;

    @TableField("create_time")
    private Date createTime;

    @Schema(description = "0正常 1删除")
    @TableField("del_flag")
    private Byte delFlag;

    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
