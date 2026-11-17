package com.qst.crop.module.upload;

import com.qst.crop.common.BusinessException;
import com.qst.crop.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件上传（图片 / 视频），保存到 app.upload-path
 */
@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    @Value("${app.upload-path}")
    private String uploadPath;

    @Value("${app.upload-url-prefix:/upload}")
    private String urlPrefix;

    @PostMapping
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("文件为空");
        }
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";
        if (!ext.matches("\\.(jpg|jpeg|png|gif|webp|mp4|pdf)\\b")) {
            throw new BusinessException("只支持图片、视频和 PDF");
        }
        String day = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String name = UUID.randomUUID().toString().replace("-", "") + ext;
        File dir = new File(uploadPath, day);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BusinessException("创建上传目录失败");
        }
        try {
            file.transferTo(new File(dir, name));
        } catch (Exception e) {
            throw new BusinessException("文件保存失败：" + e.getMessage());
        }
        return Result.ok(urlPrefix + "/" + day + "/" + name);
    }
}
