package com.ychs.web.lawyer.entity;

import lombok.Data;

import java.util.List;

/**
 * 律师档案详情VO
 * 一次性返回主表信息 + 所有附属子表集合
 */
@Data
public class LawyerDetailVO {

    /**
     * 律师基础主信息
     */
    private Lawyer lawyer;

    /**
     * 社会职务列表
     */
    private List<LawyerSocialPost> socialPostList;

    /**
     * 证书资质列表
     */
    private List<LawyerCertificate> certList;

    /**
     * 学术论文成果列表
     */
    private List<LawyerPaper> paperList;

    /**
     * 法律顾问任职单位列表
     */
    private List<LawyerLegalConsult> consultList;

    /**
     * 转所/档案调转记录列表
     */
    private List<LawyerTransferRecord> transferList;

}