package com.ychs.web.lawyer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ychs.web.lawyer.entity.LawyerTransferRecord;
import com.ychs.web.lawyer.entity.LawyerTransferRecordVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LawyerTransferRecordMapper extends BaseMapper<LawyerTransferRecord> {
    List<LawyerTransferRecordVO> getTransferList(@Param("lawyerId") String lawyerId,
                                                 @Param("name") String name,
                                                 @Param("idCard") String idCard);
}