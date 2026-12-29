package com.ychs.web.lawyer.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ychs.web.lawyer.entity.LawyerPaper;
import com.ychs.web.lawyer.mapper.LawyerPaperMapper;
import com.ychs.web.lawyer.service.LawyerPaperService;
import org.springframework.stereotype.Service;

@Service
public class LawyerPaperServiceImpl
        extends ServiceImpl<LawyerPaperMapper, LawyerPaper>
        implements LawyerPaperService {
}