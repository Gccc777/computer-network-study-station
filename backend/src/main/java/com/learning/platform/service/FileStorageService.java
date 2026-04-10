package com.learning.platform.service;

import com.learning.platform.exception.BusinessException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件存储服务
 */
@Service
@Slf4j
public class FileStorageService {

    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    @Value("${file.upload.max-size:10MB}")
    private String maxSize;

    @Value("${file.upload.allowed-types:pdf,doc,docx,png,jpg,jpeg,gif}")
    private String allowedTypes;

    private Path fileStorageLocation;
    private List<String> allowedExtensions;
    private long maxFileSize;

    @PostConstruct
    public void init() {
        this.fileStorageLocation = Paths.get(uploadPath).toAbsolutePath().normalize();
        this.allowedExtensions = Arrays.asList(allowedTypes.split(","));
        this.maxFileSize = parseSize(maxSize);

        try {
            Files.createDirectories(this.fileStorageLocation);
            log.info("文件存储目录已创建: {}", this.fileStorageLocation);
        } catch (IOException e) {
            throw new BusinessException("无法创建文件存储目录", e);
        }
    }

    /**
     * 存储文件
     */
    public String storeFile(MultipartFile file, String subDirectory) {
        // 验证文件
        validateFile(file);

        // 生成唯一文件名
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = getFileExtension(originalFilename);
        String storedFilename = UUID.randomUUID().toString() + "." + fileExtension;

        try {
            // 创建子目录
            Path targetLocation = this.fileStorageLocation.resolve(subDirectory);
            Files.createDirectories(targetLocation);

            // 存储文件
            Path targetPath = targetLocation.resolve(storedFilename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            log.info("文件已存储: {}", targetPath);
            return subDirectory + "/" + storedFilename;
        } catch (IOException e) {
            throw new BusinessException("文件存储失败: " + originalFilename, e);
        }
    }

    /**
     * 加载文件资源
     */
    public Resource loadFileAsResource(String filePath) {
        try {
            Path file = this.fileStorageLocation.resolve(filePath).normalize();
            Resource resource = new UrlResource(file.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new BusinessException("文件不存在或无法读取: " + filePath);
            }
        } catch (MalformedURLException e) {
            throw new BusinessException("文件路径无效: " + filePath, e);
        }
    }

    /**
     * 删除文件
     */
    public boolean deleteFile(String filePath) {
        try {
            Path file = this.fileStorageLocation.resolve(filePath).normalize();
            return Files.deleteIfExists(file);
        } catch (IOException e) {
            log.error("删除文件失败: {}", filePath, e);
            return false;
        }
    }

    /**
     * 验证文件
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        
        // 检查文件名
        if (originalFilename.contains("..")) {
            throw new BusinessException("文件名包含非法字符: " + originalFilename);
        }

        // 检查文件大小
        if (file.getSize() > maxFileSize) {
            throw new BusinessException("文件大小超过限制: " + maxSize);
        }

        // 检查文件类型
        String fileExtension = getFileExtension(originalFilename).toLowerCase();
        if (!allowedExtensions.contains(fileExtension)) {
            throw new BusinessException("不支持的文件类型: " + fileExtension + 
                    ", 允许的类型: " + String.join(", ", allowedExtensions));
        }
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    /**
     * 解析文件大小字符串
     */
    private long parseSize(String size) {
        size = size.toUpperCase();
        if (size.endsWith("KB")) {
            return Long.parseLong(size.replace("KB", "").trim()) * 1024;
        } else if (size.endsWith("MB")) {
            return Long.parseLong(size.replace("MB", "").trim()) * 1024 * 1024;
        } else if (size.endsWith("GB")) {
            return Long.parseLong(size.replace("GB", "").trim()) * 1024 * 1024 * 1024;
        }
        return Long.parseLong(size);
    }

    /**
     * 获取文件存储根路径
     */
    public Path getFileStorageLocation() {
        return fileStorageLocation;
    }

    /**
     * 获取文件的完整路径
     * 
     * @param storedFilename 存储的文件名（包含子目录）
     * @return 文件的完整路径字符串
     */
    public String getFilePath(String storedFilename) {
        Path filePath = this.fileStorageLocation.resolve(storedFilename).normalize();
        return filePath.toString();
    }
}
