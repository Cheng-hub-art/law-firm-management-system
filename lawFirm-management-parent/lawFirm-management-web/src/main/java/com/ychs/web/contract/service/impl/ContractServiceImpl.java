package com.ychs.web.contract.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ychs.utils.ResultUtils;
import com.ychs.utils.ResultVo;
import com.ychs.web.contract.entity.*;
import com.ychs.web.contract.mapper.ContractMapper;
import com.ychs.web.contract.service.ContractChangeRecordService;
import com.ychs.web.contract.service.ContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;


@Service
public class ContractServiceImpl extends ServiceImpl<ContractMapper, Contract>
        implements ContractService {

    @Autowired
    private ContractMapper contractMapper;
    @Autowired
    private ContractChangeRecordService changeRecordService;

    @Override
    public ResultVo addContract(Contract contract) {
        if (contract.getContractNo() == null || contract.getContractNo().trim().isEmpty()) {
            return ResultUtils.error("合同号不能为空");
        }
        if (contract.getBillingType() == null) {
            return ResultUtils.error("请选择收费方式");
        }
        Long count = contractMapper.selectCount(new LambdaQueryWrapper<Contract>()
                .eq(Contract::getContractNo, contract.getContractNo())
                .eq(Contract::getDelFlag, (byte) 0));
        if (count > 0) {
            return ResultUtils.error("合同号已存在, 请勿重复登记");
        }
        contract.setContractAmount(contract.getContractAmount() == null ? BigDecimal.ZERO : contract.getContractAmount());
        // 开发票: 管理费、收案金额强制为0
        if (contract.getBillingType() == 1) {
            contract.setManageFee(BigDecimal.ZERO);
            contract.setCaseAmount(BigDecimal.ZERO);
        }
        contract.setStatus(0);
        contract.setDirectorFilled((byte) 0);
        contract.setIsReturned((byte) 0);
        contract.setDelFlag((byte) 0);
        contract.setCreateTime(new Date());
        boolean save = contractMapper.insert(contract) > 0;
        if (save) {
            return ResultUtils.success("合同登记成功", contract);
        }
        return ResultUtils.error("登记失败");
    }

    @Override
    public ResultVo directorFill(Long id, ContractDirectorParm parm) {
        Contract c = contractMapper.selectById(id);
        if (c == null || c.getDelFlag() == 1) {
            return ResultUtils.error("合同不存在");
        }
        if (c.getStatus() == null || c.getStatus() == 3) {
            return ResultUtils.error("已解除的合同不能填写");
        }
        BigDecimal manageFee = parm.getManageFee() == null ? BigDecimal.ZERO : parm.getManageFee();
        BigDecimal caseAmount = parm.getCaseAmount() == null ? BigDecimal.ZERO : parm.getCaseAmount();
        // 开发票强制0
        if (c.getBillingType() != null && c.getBillingType() == 1) {
            manageFee = BigDecimal.ZERO;
            caseAmount = BigDecimal.ZERO;
        }
        LambdaUpdateWrapper<Contract> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Contract::getId, id)
                .set(Contract::getManageFee, manageFee)
                .set(Contract::getCaseAmount, caseAmount)
                .set(Contract::getPayTime, parm.getPayTime())
                .set(Contract::getRemark, parm.getRemark())
                .set(Contract::getDirectorFilled, (byte) 1)
                .set(Contract::getStatus, 1)
                .set(Contract::getUpdateTime, new Date());
        contractMapper.update(null, wrapper);
        return ResultUtils.success("主任填写完成");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVo applyChange(ContractChangeRecord record) {
        Contract c = contractMapper.selectById(record.getContractId());
        if (c == null || c.getDelFlag() == 1) {
            return ResultUtils.error("合同不存在");
        }
        if (c.getStatus() != null && c.getStatus() == 3) {
            return ResultUtils.error("已解除的合同不能变更");
        }
        if (record.getChangeType() == null || (record.getChangeType() != 1 && record.getChangeType() != 2)) {
            return ResultUtils.error("变更类型不正确");
        }
        BigDecimal feeDelta = record.getChangeAmount() == null ? BigDecimal.ZERO : record.getChangeAmount();
        BigDecimal manageDelta = record.getManageFeeChange() == null ? BigDecimal.ZERO : record.getManageFeeChange();
        // 退费取负数
        if (record.getChangeType() == 2) {
            feeDelta = feeDelta.negate();
            manageDelta = manageDelta.negate();
        }
        BigDecimal oldAmount = c.getContractAmount() == null ? BigDecimal.ZERO : c.getContractAmount();
        BigDecimal oldManage = c.getManageFee() == null ? BigDecimal.ZERO : c.getManageFee();
        c.setContractAmount(oldAmount.add(feeDelta));
        c.setManageFee(oldManage.add(manageDelta));
        c.setStatus(2);
        c.setUpdateTime(new Date());
        contractMapper.updateById(c);
        // 变更留痕
        record.setId(null);
        record.setDelFlag((byte) 0);
        record.setCreateTime(new Date());
        changeRecordService.save(record);
        return ResultUtils.success("合同变更成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVo terminate(Long id, String fileUrl) {
        Contract c = contractMapper.selectById(id);
        if (c == null || c.getDelFlag() == 1) {
            return ResultUtils.error("合同不存在");
        }
        if (c.getStatus() != null && c.getStatus() == 3) {
            return ResultUtils.error("该合同已解除");
        }
        c.setContractAmount(BigDecimal.ZERO);
        c.setManageFee(BigDecimal.ZERO);
        c.setCaseAmount(BigDecimal.ZERO);
        c.setStatus(3);
        c.setTerminateFileUrl(fileUrl);
        c.setTerminateTime(new Date());
        c.setUpdateTime(new Date());
        contractMapper.updateById(c);
        return ResultUtils.success("合同已解除");
    }

    @Override
    public ResultVo returnContract(Long id, String pdfUrl) {
        Contract c = contractMapper.selectById(id);
        if (c == null || c.getDelFlag() == 1) {
            return ResultUtils.error("合同不存在");
        }
        c.setReturnPdfUrl(pdfUrl);
        c.setReturnTime(new Date());
        c.setIsReturned((byte) 1);
        c.setReturnDate(new Date());
        c.setUpdateTime(new Date());
        contractMapper.updateById(c);
        return ResultUtils.success("合同收回登记成功");
    }

    @Override
    public ResultVo getDetail(Long id) {
        Contract c = contractMapper.selectById(id);
        if (c == null || c.getDelFlag() == 1) {
            return ResultUtils.error("合同不存在");
        }
        ContractVO vo = new ContractVO();
        org.springframework.beans.BeanUtils.copyProperties(c, vo);
        List<ContractChangeRecord> changeList = changeRecordService.list(
                new LambdaQueryWrapper<ContractChangeRecord>()
                        .eq(ContractChangeRecord::getContractId, id)
                        .eq(ContractChangeRecord::getDelFlag, (byte) 0)
                        .orderByDesc(ContractChangeRecord::getCreateTime));
        ContractDetailVO detail = new ContractDetailVO();
        detail.setContract(vo);
        detail.setChangeList(changeList);
        return ResultUtils.success("查询成功", detail);
    }

    @Override
    public Page<ContractVO> getContractPage(Page<ContractVO> page, ContractStatsParam param) {
        return contractMapper.getContractList(page, param);
    }

    @Override
    public List<StatsRowVO> manageFeeByType(ContractStatsParam param) {
        return contractMapper.manageFeeByType(param);
    }

    @Override
    public List<StatsRowVO> manageFeeByLawyer(ContractStatsParam param) {
        return contractMapper.manageFeeByLawyer(param);
    }

    @Override
    public List<StatsRowVO> caseSummary(ContractStatsParam param) {
        return contractMapper.caseSummary(param);
    }

    @Override
    public List<StatsRowVO> collectStats(ContractStatsParam param) {
        return contractMapper.collectStats(param);
    }
}