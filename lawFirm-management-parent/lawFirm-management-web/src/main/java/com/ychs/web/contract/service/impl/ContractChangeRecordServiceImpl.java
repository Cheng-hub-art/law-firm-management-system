package com.ychs.web.contract.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ychs.web.contract.entity.ContractChangeRecord;
import com.ychs.web.contract.mapper.ContractChangeRecordMapper;
import com.ychs.web.contract.service.ContractChangeRecordService;
import org.springframework.stereotype.Service;

@Service
public class ContractChangeRecordServiceImpl
        extends ServiceImpl<ContractChangeRecordMapper, ContractChangeRecord>
        implements ContractChangeRecordService {
}