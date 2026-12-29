package com.ychs.web.lawyer.controller;

import com.ychs.utils.ResultUtils;
import com.ychs.utils.ResultVo;
import com.ychs.web.lawyer.entity.LawyerCertificate;
import com.ychs.web.lawyer.service.LawyerCertificateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/api/lawyer/certificate")
public class LawyerCertificateController {

    @Autowired
    private LawyerCertificateService certificateService;

    @PostMapping
    public ResultVo add(@RequestBody LawyerCertificate entity) {
        entity.setCreateTime(new Date());
        entity.setDelFlag((byte) 0);
        boolean save = certificateService.save(entity);
        if (save) {
            return ResultUtils.success("新增证书成功");
        }
        return ResultUtils.error("新增证书失败");
    }

    @PutMapping
    public ResultVo update(@RequestBody LawyerCertificate entity) {
        entity.setUpdateTime(new Date());
        boolean update = certificateService.updateById(entity);
        if (update) {
            return ResultUtils.success("修改证书成功");
        }
        return ResultUtils.error("修改证书失败");
    }

    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable Long id) {
        if (id == null) {
            return ResultUtils.error("id不能为空");
        }
        LawyerCertificate cert = new LawyerCertificate();
        cert.setId(id);
        cert.setDelFlag((byte) 1);
        boolean flag = certificateService.updateById(cert);
        if (flag) {
            return ResultUtils.success("删除成功");
        }
        return ResultUtils.error("删除失败");
    }
}