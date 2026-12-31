package com.pet.adopt.controller;

import com.pet.adopt.common.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/common")
public class FileController {

    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 通用文件上传接口
     */
    @PostMapping("/upload")
    public R<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return R.error("上传文件不能为空");
        }

        // 1. 获取原始文件名和后缀
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            return R.error("文件格式不正确");
        }
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));

        // 2. 生成新的文件名 (UUID + 后缀)，防止重名
        String fileName = UUID.randomUUID().toString() + suffix;

        // 3. 确保存储目录存在
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 4. 保存文件
        try {
            file.transferTo(new File(dir, fileName));
            log.info("文件上传成功: {}", fileName);
            // 返回文件名，前端拼接路径访问
            return R.success(fileName);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return R.error("文件上传失败：" + e.getMessage());
        }
    }
}
