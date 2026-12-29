package com.ychs.web.lawyer.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ychs.web.lawyer.entity.LawyerCertificate;
import com.ychs.web.lawyer.mapper.LawyerCertificateMapper;
import com.ychs.web.lawyer.service.LawyerCertificateService;
import org.springframework.stereotype.Service;

@Service
public class LawyerCertificateServiceImpl
        extends ServiceImpl<LawyerCertificateMapper, LawyerCertificate>
        implements LawyerCertificateService {
}