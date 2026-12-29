package com.ychs.web.lawyer.controller;

import com.ychs.utils.ResultUtils;
import com.ychs.utils.ResultVo;
import com.ychs.web.lawyer.entity.LawyerSocialPost;
import com.ychs.web.lawyer.service.LawyerSocialPostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/api/lawyer/socialPost")
public class LawyerSocialPostController {

    @Autowired
    private LawyerSocialPostService lawyerSocialPostService;

    @PostMapping
    public ResultVo add(@RequestBody LawyerSocialPost entity) {
        entity.setCreateTime(new Date());
        entity.setDelFlag((byte) 0);
        boolean save = lawyerSocialPostService.save(entity);
        if (save) {
            return ResultUtils.success("新增成功");
        }
        return ResultUtils.error("新增失败");
    }

    @PutMapping
    public ResultVo update(@RequestBody LawyerSocialPost entity) {
        entity.setUpdateTime(new Date());
        boolean update = lawyerSocialPostService.updateById(entity);
        if (update) {
            return ResultUtils.success("修改成功");
        }
        return ResultUtils.error("修改失败");
    }

    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable Long id) {
        if (id == null) {
            return ResultUtils.error("id不能为空");
        }
        LawyerSocialPost data = new LawyerSocialPost();
        data.setId(id);
        data.setDelFlag((byte) 1);
        boolean flag = lawyerSocialPostService.updateById(data);
        if (flag) {
            return ResultUtils.success("删除成功");
        }
        return ResultUtils.error("删除失败");
    }
}