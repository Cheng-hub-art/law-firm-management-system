package com.ychs.web.lawyer.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ychs.web.lawyer.entity.LawyerSocialPost;
import com.ychs.web.lawyer.mapper.LawyerSocialPostMapper;
import com.ychs.web.lawyer.service.LawyerSocialPostService;
import org.springframework.stereotype.Service;

@Service
public class LawyerSocialPostServiceImpl
        extends ServiceImpl<LawyerSocialPostMapper, LawyerSocialPost>
        implements LawyerSocialPostService {
}