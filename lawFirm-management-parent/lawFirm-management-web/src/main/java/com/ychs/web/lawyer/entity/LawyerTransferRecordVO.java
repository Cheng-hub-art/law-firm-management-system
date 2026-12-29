/*
 * 章鱼小橙 拥有本软件版权 2024-2028 并保留所有权利。
 * Copyright 2024-2028, YCHS Information&Science Technology Co.,Ltd,
 * All rights reserved.
 */
package com.ychs.web.lawyer.entity;

/**
 *
 * @author zhangyucheng
 * @version 1.0
 */

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 转所记录查询VO
 * 联查律师表，附带律师姓名和身份证号
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LawyerTransferRecordVO extends LawyerTransferRecord {

    /**
     * 律师姓名
     */
    private String lawyerName;

    /**
     * 身份证号
     */
    private String idCard;
}
