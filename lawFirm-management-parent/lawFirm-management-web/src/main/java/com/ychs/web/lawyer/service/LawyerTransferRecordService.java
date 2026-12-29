package com.ychs.web.lawyer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ychs.web.lawyer.entity.LawyerTransferRecord;
import com.ychs.web.lawyer.entity.LawyerTransferRecordVO;

import java.util.List;

public interface LawyerTransferRecordService extends IService<LawyerTransferRecord> {
    List<LawyerTransferRecordVO> getTransferList(String lawyerId, String name, String idCard);
}