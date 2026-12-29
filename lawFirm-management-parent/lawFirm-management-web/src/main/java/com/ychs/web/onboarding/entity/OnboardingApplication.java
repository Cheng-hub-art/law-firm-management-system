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
 * 入所申请表
 * </p>
 *
 * @author yucheng
 * @since 2026-08-18
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("onboarding_application")
@Schema(name = "OnboardingApplication", description = "$!{table.comment}")
public class OnboardingApplication extends Model<OnboardingApplication> {

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "姓名")
    @TableField("name")
    private String name;

    @Schema(description = "性别 1男 2女")
    @TableField("gender")
    private Byte gender;

    @Schema(description = "出生日期")
    @TableField("birth_date")
    private Date birthDate;

    @Schema(description = "民族")
    @TableField("nation")
    private String nation;

    @Schema(description = "政治面貌")
    @TableField("political_status")
    private String politicalStatus;

    @Schema(description = "身份证号")
    @TableField("id_card")
    private String idCard;

    @Schema(description = "手机号")
    @TableField("phone")
    private String phone;

    @Schema(description = "邮箱")
    @TableField("email")
    private String email;

    @Schema(description = "现居住地")
    @TableField("address")
    private String address;

    @Schema(description = "毕业院校")
    @TableField("graduate_school")
    private String graduateSchool;

    @Schema(description = "专业")
    @TableField("major")
    private String major;

    @Schema(description = "学历")
    @TableField("education")
    private String education;

    @Schema(description = "执业证号")
    @TableField("practice_cert_no")
    private String practiceCertNo;

    @Schema(description = "取得职业资格日期")
    @TableField("qualification_get_date")
    private Date qualificationGetDate;

    @Schema(description = "律师类型 1专职 2兼职")
    @TableField("lawyer_type")
    private Byte lawyerType;

    @Schema(description = "兼职工作单位")
    @TableField("part_time_company")
    private String partTimeCompany;

    @Schema(description = "业务特长,逗号分隔")
    @TableField("business_specialty")
    private String businessSpecialty;

    @Schema(description = "期望入所日期")
    @TableField("hire_date")
    private Date hireDate;

    @Schema(description = "蓝底照片附件地址")
    @TableField("photo_url")
    private String photoUrl;

    @Schema(description = "个人简历附件地址")
    @TableField("resume_url")
    private String resumeUrl;

    @Schema(description = "0草稿 1待审核 2已通过 3已驳回")
    @TableField("status")
    private Integer status;

    @Schema(description = "审核人")
    @TableField("audit_by")
    private Long auditBy;

    @Schema(description = "审核时间")
    @TableField("audit_time")
    private Date auditTime;

    @Schema(description = "审核意见")
    @TableField("audit_comment")
    private String auditComment;

    @Schema(description = "转档生成的律师档案ID")
    @TableField("lawyer_id")
    private Long lawyerId;

    @Schema(description = "申请人")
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
