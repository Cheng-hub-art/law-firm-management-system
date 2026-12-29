package com.ychs.web.lawyer.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ychs.utils.ResultUtils;
import com.ychs.utils.ResultVo;
import com.ychs.web.lawyer.entity.Lawyer;
import com.ychs.web.lawyer.entity.LawyerDetailVO;
import com.ychs.web.lawyer.entity.LawyerParam;
import com.ychs.web.lawyer.service.LawyerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * <p>
 * 律师基础信息主表 前端控制器
 * </p>
 *
 * @author shengyuee
 * @since 2026-08-12
 */
@RestController
@RequestMapping("/api/lawyer")
public class LawyerController {
    @Autowired
    private LawyerService lawyerService;

    /**
     * 新增律师档案信息
     * @param lawyer
     * @return
     */
    @PostMapping
    public ResultVo add(@RequestBody Lawyer lawyer){
        lawyer.setCreateTime(new Date());
        lawyer.setDelFlag((byte) 0);
        boolean flag = lawyerService.save(lawyer);
        if(flag){
           return  ResultUtils.success("新增成功");
        }
        return ResultUtils.error("新增失败");
    }

    /**
     * 修改档案信息
     * @param lawyer
     * @return
     */
    @PutMapping
    public ResultVo update(@RequestBody Lawyer lawyer){
        lawyer.setUpdateTime(new Date());
        boolean flag = lawyerService.updateById(lawyer);
        if(flag){
            return  ResultUtils.success("修改成功");
        }
        return ResultUtils.error("修改失败");
    }

    /**
     * 删除档案信息
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id){
        if(id == null){
           return ResultUtils.error("没有传入id");
        }
        // 物理删除
//        boolean flag = lawyerService.removeById(id);
        // 逻辑删除
        Lawyer lawyer = new Lawyer();
        lawyer.setId(id);
        lawyer.setDelFlag((byte) 1);
        boolean flag = lawyerService.updateById(lawyer);
        if(flag){
            return ResultUtils.success("删除成功");
        }else{
            return ResultUtils.error("删除失败");
        }
    }


    @GetMapping("/getList")
    public ResultVo getList( LawyerParam lawyerParam){
        Page<Lawyer> page = new Page<>(lawyerParam.getCurrentPage(), lawyerParam.getPageSize());
        LambdaQueryWrapper<Lawyer> wrapper = new LambdaQueryWrapper<Lawyer>();
        wrapper.eq(Lawyer::getDelFlag,0);
        if(lawyerParam.getName() != null && !lawyerParam.getName().isEmpty()){
            wrapper.like(Lawyer::getName,lawyerParam.getName());
        }
        Page<Lawyer> data = lawyerService.page(page, wrapper);
        return ResultUtils.success("查询成功",data);
    }

    /**
     * 获取律师完整档案（主信息+所有附属记录VO）
     * @param lawyerId 律师ID
     * @return ResultVo<LawyerDetailVO>
     */
    @GetMapping("/detail/{lawyerId}")
    public ResultVo getLawyerFullDetail(@PathVariable Long lawyerId){
        if(lawyerId == null){
            return ResultUtils.error("律师ID不能为空");
        }
        LawyerDetailVO vo = lawyerService.getFullLawyerDetail(lawyerId);
        return ResultUtils.success("查询成功", vo);
    }
}
