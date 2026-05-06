package com.tourism.file.service;

import com.tourism.attraction.entity.Attraction;
import com.tourism.attraction.mapper.AttractionMapper;
import com.tourism.file.entity.FileRecord;
import com.tourism.file.mapper.FileRecordMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileService {

    private final Path uploadDir;
    private final FileRecordMapper fileRecordMapper;

    public FileService(@Value("${file.upload-dir}") String uploadDirStr,
                       FileRecordMapper fileRecordMapper) throws IOException {
        this.uploadDir = Paths.get(uploadDirStr).toAbsolutePath().normalize();
        this.fileRecordMapper = fileRecordMapper;
        Files.createDirectories(this.uploadDir);
    }

    /**
     * 上传文件
     *
     * @param file   上传的文件
     * @param userId 上传用户ID
     * @return 文件记录（含访问URL）
     */
    public FileRecord upload(MultipartFile file, Long userId) throws IOException {
        // 生成唯一存储名
        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        String storedName = UUID.randomUUID().toString().replace("-", "") + ext;

        // 保存到本地磁盘
        Path targetPath = uploadDir.resolve(storedName);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        // 保存记录
        FileRecord record = new FileRecord();
        record.setUserId(userId);
        record.setOriginalName(originalName);
        record.setStoredName(storedName);
        record.setUrl("/api/uploads/" + storedName);
        record.setSize(file.getSize());
        record.setMimeType(file.getContentType());
        fileRecordMapper.insert(record);

        return record;
    }

    /**
     * 删除文件
     */
    public void delete(Long fileId) {
        FileRecord record = fileRecordMapper.selectById(fileId);
        if (record == null) return;

        try {
            Files.deleteIfExists(uploadDir.resolve(record.getStoredName()));
        } catch (IOException ignored) {}

        fileRecordMapper.deleteById(fileId);
    }
}
