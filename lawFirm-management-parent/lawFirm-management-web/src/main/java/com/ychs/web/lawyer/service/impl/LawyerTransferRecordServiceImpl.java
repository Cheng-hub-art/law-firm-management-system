package com.ychs.web.lawyer.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ychs.web.lawyer.entity.LawyerTransferRecord;
import com.ychs.web.lawyer.entity.LawyerTransferRecordVO;
import com.ychs.web.lawyer.mapper.LawyerTransferRecordMapper;
import com.ychs.web.lawyer.service.LawyerTransferRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LawyerTransferRecordServiceImpl
        extends ServiceImpl<LawyerTransferRecordMapper, LawyerTransferRecord>
        implements LawyerTransferRecordService {
    @Autowired
    private LawyerTransferRecordMapper lawyerTransferRecordMapper;
    @Override
    public List<LawyerTransferRecordVO> getTransferList(String lawyerId, String name, String idCard) {
        return lawyerTransferRecordMapper.getTransferList(lawyerId, name, idCard);
    }

}