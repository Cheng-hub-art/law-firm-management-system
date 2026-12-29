package com.ychs.web.lawyer.controller;

import com.ychs.utils.ResultUtils;
import com.ychs.utils.ResultVo;
import com.ychs.web.lawyer.entity.LawyerLegalConsult;
import com.ychs.web.lawyer.service.LawyerLegalConsultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/api/lawyer/legalConsult")
public class LawyerLegalConsultController {

    @Autowired
    private LawyerLegalConsultService consultService;

    @PostMapping
    public ResultVo add(@RequestBody LawyerLegalConsult entity) {
        entity.setCreateTime(new Date());
        entity.setDelFlag((byte) 0);
        boolean save = consultService.save(entity);
        if (save) {
            return ResultUtils.success("新增顾问单位成功");
        }
        return ResultUtils.error("新增顾问单位失败");
    }

    @PutMapping
    public ResultVo update(@RequestBody LawyerLegalConsult entity) {
        entity.setUpdateTime(new Date());
        boolean update = consultService.updateById(entity);
        if (update) {
            return ResultUtils.success("修改顾问单位成功");
        }
        return ResultUtils.error("修改顾问单位失败");
    }

    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable Long id) {
        if (id == null) {
            return ResultUtils.error("id不能为空");
        }
        LawyerLegalConsult entity = new LawyerLegalConsult();
        entity.setId(id);
        entity.setDelFlag((byte) 1);
        boolean flag = consultService.updateById(entity);
        if (flag) {
            return ResultUtils.success("删除成功");
        }
        return ResultUtils.error("删除失败");
    }
}