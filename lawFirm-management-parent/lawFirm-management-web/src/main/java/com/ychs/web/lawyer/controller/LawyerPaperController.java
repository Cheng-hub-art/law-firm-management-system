package com.ychs.web.lawyer.controller;

import com.ychs.utils.ResultUtils;
import com.ychs.utils.ResultVo;
import com.ychs.web.lawyer.entity.LawyerPaper;
import com.ychs.web.lawyer.service.LawyerPaperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/api/lawyer/paper")
public class LawyerPaperController {

    @Autowired
    private LawyerPaperService lawyerPaperService;

    @PostMapping
    public ResultVo add(@RequestBody LawyerPaper entity) {
        entity.setCreateTime(new Date());
        entity.setDelFlag((byte) 0);
        boolean save = lawyerPaperService.save(entity);
        if (save) {
            return ResultUtils.success("新增论文成功");
        }
        return ResultUtils.error("新增论文失败");
    }

    @PutMapping
    public ResultVo update(@RequestBody LawyerPaper entity) {
        entity.setUpdateTime(new Date());
        boolean update = lawyerPaperService.updateById(entity);
        if (update) {
            return ResultUtils.success("修改论文成功");
        }
        return ResultUtils.error("修改论文失败");
    }

    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable Long id) {
        if (id == null) {
            return ResultUtils.error("id不能为空");
        }
        LawyerPaper paper = new LawyerPaper();
        paper.setId(id);
        paper.setDelFlag((byte) 1);
        boolean flag = lawyerPaperService.updateById(paper);
        if (flag) {
            return ResultUtils.success("删除成功");
        }
        return ResultUtils.error("删除失败");
    }
}