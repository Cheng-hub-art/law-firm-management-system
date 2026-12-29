package com.ychs.web.attachment.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ychs.utils.ResultUtils;
import com.ychs.utils.ResultVo;
import com.ychs.web.attachment.entity.Attachment;
import com.ychs.web.attachment.service.AttachmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Set;
import java.util.UUID;

/**
 * <p>
 * 附件表 前端控制器
 * </p>
 *
 * @author yucheng
 * @since 2026-08-18
 */
@RestController
@RequestMapping("/api/attachment")
public class AttachmentController {

    @Value("${web.uploadpath}")
    private String uploadPath;

    @Autowired
    private AttachmentService attachmentService;

    /** 允许上传的文档扩展名 */
    private static final Set<String> ALLOWED_EXTS =
            Set.of("doc", "docx", "xls", "xlsx", "pdf", "txt", "ppt", "pptx", "wps");

    /**
     * 上传附件
     */
    @PostMapping("/upload")
    public ResultVo upload(@RequestParam("file") MultipartFile file,
                           @RequestParam(value = "attachmentType", required = false) Integer attachmentType,
                           @RequestParam(value = "remark", required = false) String remark) {
        if (file == null || file.isEmpty()) {
            return ResultUtils.error("文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.contains(".")) {
            return ResultUtils.error("文件名不合法");
        }
        String ext = originalName.substring(originalName.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_EXTS.contains(ext)) {
            return ResultUtils.error("仅支持上传 Word/Excel/PDF 等文档附件");
        }
        String subDir = uploadPath + "attachment/";
        File dir = new File(subDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String newName = UUID.randomUUID() + "." + ext;
        try {
            file.transferTo(new File(subDir, newName));
        } catch (Exception e) {
            return ResultUtils.error("上传失败");
        }
        Attachment attachment = new Attachment();
        attachment.setFileName(originalName);
        attachment.setFilePath("attachment/" + newName);
        attachment.setFileSize(file.getSize());
        attachment.setFileExt(ext);
        attachment.setAttachmentType(attachmentType == null ? 4 : attachmentType);
        attachment.setRemark(remark);
        attachment.setDownloadCount(0);
        attachment.setDelFlag((byte) 0);
        attachment.setCreateTime(new Date());
        attachmentService.save(attachment);
        return ResultUtils.success("上传成功", attachment);
    }

    /**
     * 附件列表(分页+条件筛选)
     */
    @GetMapping("/list")
    public ResultVo list(@RequestParam(value = "pageNum", defaultValue = "1") long pageNum,
                         @RequestParam(value = "pageSize", defaultValue = "10") long pageSize,
                         @RequestParam(value = "fileName", required = false) String fileName,
                         @RequestParam(value = "attachmentType", required = false) Integer attachmentType) {
        Page<Attachment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Attachment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attachment::getDelFlag, (byte) 0)
                .eq(attachmentType != null, Attachment::getAttachmentType, attachmentType)
                .like(StringUtils.hasText(fileName), Attachment::getFileName, fileName)
                .orderByDesc(Attachment::getCreateTime);
        return ResultUtils.success("查询成功", attachmentService.page(page, wrapper));
    }

    /**
     * 下载附件(带原始文件名,下载次数+1)
     */
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        Attachment attachment = attachmentService.getById(id);
        if (attachment == null || attachment.getDelFlag() == 1) {
            return ResponseEntity.notFound().build();
        }
        File file = new File(uploadPath + attachment.getFilePath());
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }
        attachmentService.increaseDownloadCount(id);
        String encodedName = URLEncoder.encode(attachment.getFileName(), StandardCharsets.UTF_8)
                .replace("+", "%20");
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName)
                .body(new FileSystemResource(file));
    }

    /**
     * 删除附件(软删除+删除磁盘文件)
     */
    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable Long id) {
        Attachment attachment = attachmentService.getById(id);
        if (attachment == null) {
            return ResultUtils.error("附件不存在");
        }
        File file = new File(uploadPath + attachment.getFilePath());
        if (file.exists()) {
            file.delete();
        }
        Attachment update = new Attachment();
        update.setId(id);
        update.setDelFlag((byte) 1);
        update.setUpdateTime(new Date());
        attachmentService.updateById(update);
        return ResultUtils.success("删除成功");
    }
}
