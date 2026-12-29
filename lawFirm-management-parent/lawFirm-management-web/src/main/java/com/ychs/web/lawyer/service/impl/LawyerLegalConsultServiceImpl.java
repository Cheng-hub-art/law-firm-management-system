package com.ychs.web.lawyer.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ychs.web.lawyer.entity.LawyerLegalConsult;
import com.ychs.web.lawyer.mapper.LawyerLegalConsultMapper;
import com.ychs.web.lawyer.service.LawyerLegalConsultService;
import org.springframework.stereotype.Service;

@Service
public class LawyerLegalConsultServiceImpl
        extends ServiceImpl<LawyerLegalConsultMapper, LawyerLegalConsult>
        implements LawyerLegalConsultService {
}