package com.ychs.web.lawyer.controller;

import com.ychs.utils.ResultUtils;
import com.ychs.utils.ResultVo;
import com.ychs.web.lawyer.entity.LawyerTransferRecord;
import com.ychs.web.lawyer.entity.LawyerTransferRecordVO;
import com.ychs.web.lawyer.service.LawyerTransferRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/lawyer/transfer")
public class LawyerTransferController {

    @Autowired
    private LawyerTransferRecordService transferRecordService;

    @PostMapping
    public ResultVo add(@RequestBody LawyerTransferRecord record) {
        record.setCreateTime(new Date());
        record.setDelFlag((byte) 0);
        if (record.getStatus() == null) {
            record.setStatus(0);
        }
        boolean save = transferRecordService.save(record);
        if (save) {
            return ResultUtils.success("调转记录提交成功");
        }
        return ResultUtils.error("提交失败");
    }

    @PutMapping
    public ResultVo update(@RequestBody LawyerTransferRecord record) {
        record.setUpdateTime(new Date());
        boolean update = transferRecordService.updateById(record);
        if (update) {
            return ResultUtils.success("修改成功");
        }
        return ResultUtils.error("修改失败");
    }

    /**
     * 行政主任确认审批
     */
    @PutMapping("/audit/{recordId}")
    public ResultVo confirmTransfer(@PathVariable("recordId") Long recordId) {
        if (recordId == null) {
            return ResultUtils.error("记录ID不能为空");
        }
        LawyerTransferRecord record = new LawyerTransferRecord();
        record.setId(recordId);
        record.setStatus(1);
        record.setUpdateTime(new Date());
        boolean flag = transferRecordService.updateById(record);
        if (flag) {
            return ResultUtils.success("审批确认完成");
        }
        return ResultUtils.error("审批确认失败");
    }

    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable Long id) {
        LawyerTransferRecord entity = new LawyerTransferRecord();
        entity.setId(id);
        entity.setDelFlag((byte) 1);
        boolean flag = transferRecordService.updateById(entity);
        if (flag) {
            return ResultUtils.success("删除成功");
        }
        return ResultUtils.error("删除失败");
    }

    /**
     * 转所记录列表查询
     * lawyerId / name / idCard 三个条件均可选，可单独使用也可组合；全为空时返回全部记录
     * @param lawyerId 律师ID
     * @param name 律师姓名(模糊匹配)
     * @param idCard 身份证号(模糊匹配)
     * @return
     */
    @GetMapping("/list")
    public ResultVo getTransferList(@RequestParam(value = "lawyerId", required = false) String lawyerId,
                                    @RequestParam(value = "name", required = false) String name,
                                    @RequestParam(value = "idCard", required = false) String idCard){
        List<LawyerTransferRecordVO> list = transferRecordService.getTransferList(lawyerId, name, idCard);
        return ResultUtils.success("查询成功",list);
    }

//    /**
//     * 搜索栏：根据律师姓名或身份证号模糊查询转所记录
//     * @param keyword 律师姓名或身份证号，为空时返回全部未删除记录
//     * @return
//     */
//    @GetMapping("/search")
//    public ResultVo searchTransferList(@RequestParam(value = "keyword", required = false) String keyword){
//        List<LawyerTransferRecordVO> list = transferRecordService.searchTransferList(keyword);
//        return ResultUtils.success("查询成功",list);
//    }
}