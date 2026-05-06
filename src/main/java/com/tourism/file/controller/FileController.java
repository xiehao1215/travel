package com.tourism.file.controller;

import com.tourism.common.Result;
import com.tourism.file.entity.FileRecord;
import com.tourism.file.service.FileService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/file")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/upload")
    public Result<FileRecord> upload(HttpServletRequest request,
                                     @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.badRequest("请选择要上传的文件");
        }
        Long userId = (Long) request.getAttribute("userId");
        try {
            FileRecord record = fileService.upload(file, userId);
            return Result.created(record);
        } catch (IOException e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        fileService.delete(id);
        return Result.success();
    }
}
