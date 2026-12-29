package com.ychs.web.lawyer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ychs.web.lawyer.entity.*;
import com.ychs.web.lawyer.mapper.LawyerMapper;
import com.ychs.web.lawyer.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 律师基础信息主表 服务实现类
 * </p>
 *
 * @author shengyuee
 * @since 2026-08-12
 */
@Service
public class LawyerServiceImpl extends ServiceImpl<LawyerMapper, Lawyer> implements LawyerService {
    @Autowired
    private LawyerSocialPostService lawyerSocialPostService;
    @Autowired
    private LawyerCertificateService lawyerCertificateService;
    @Autowired
    private LawyerPaperService lawyerPaperService;
    @Autowired
    private LawyerLegalConsultService lawyerLegalConsultService;
    @Autowired
    private LawyerTransferRecordService lawyerTransferRecordService;
    @Override
    public LawyerDetailVO getFullLawyerDetail(Long lawyerId) {
        LawyerDetailVO vo = new LawyerDetailVO();
        // 主信息
        Lawyer lawyer = this.getById(lawyerId);
        vo.setLawyer(lawyer);

        // 社会职务
        LambdaQueryWrapper<LawyerSocialPost> postWrapper = new LambdaQueryWrapper<>();
        postWrapper.eq(LawyerSocialPost::getLawyerId, lawyerId)
                .eq(LawyerSocialPost::getDelFlag, (byte) 0);
        List<LawyerSocialPost> socialPostList = lawyerSocialPostService.list(postWrapper);
        vo.setSocialPostList(socialPostList);

        // 证书
        LambdaQueryWrapper<LawyerCertificate> certWrapper = new LambdaQueryWrapper<>();
        certWrapper.eq(LawyerCertificate::getLawyerId, lawyerId)
                .eq(LawyerCertificate::getDelFlag, (byte) 0);
        List<LawyerCertificate> certList = lawyerCertificateService.list(certWrapper);
        vo.setCertList(certList);

        // 论文
        LambdaQueryWrapper<LawyerPaper> paperWrapper = new LambdaQueryWrapper<>();
        paperWrapper.eq(LawyerPaper::getLawyerId, lawyerId)
                .eq(LawyerPaper::getDelFlag, (byte) 0);
        List<LawyerPaper> paperList = lawyerPaperService.list(paperWrapper);
        vo.setPaperList(paperList);

        // 法律顾问
        LambdaQueryWrapper<LawyerLegalConsult> consultWrapper = new LambdaQueryWrapper<>();
        consultWrapper.eq(LawyerLegalConsult::getLawyerId, lawyerId)
                .eq(LawyerLegalConsult::getDelFlag, (byte) 0);
        List<LawyerLegalConsult> consultList = lawyerLegalConsultService.list(consultWrapper);
        vo.setConsultList(consultList);

        // 调转记录，倒序
        LambdaQueryWrapper<LawyerTransferRecord> transferWrapper = new LambdaQueryWrapper<>();
        transferWrapper.eq(LawyerTransferRecord::getLawyerId, lawyerId)
                .eq(LawyerTransferRecord::getDelFlag, (byte) 0)
                .orderByDesc(LawyerTransferRecord::getTransferDate);
        List<LawyerTransferRecord> transferList = lawyerTransferRecordService.list(transferWrapper);
        vo.setTransferList(transferList);

        return vo;
    }
}
