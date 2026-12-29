package com.ychs.web.lawyer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ychs.web.lawyer.entity.Lawyer;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 律师基础信息主表 Mapper 接口
 * </p>
 *
 * @author shengyuee
 * @since 2026-08-12
 */
@Mapper
public interface LawyerMapper extends BaseMapper<Lawyer> {

}
