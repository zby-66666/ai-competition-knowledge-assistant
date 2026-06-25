package com.assf.competition.service;

import com.assf.competition.domain.entity.SysFile;
import com.assf.competition.domain.vo.FileVO;
import com.assf.competition.exception.BusinessException;
import com.assf.competition.mapper.SysFileMapper;
import com.assf.competition.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileService {
    
    private final SysFileMapper fileMapper;
    
    @Value("${file.upload.path}")
    private String uploadPath;
    
    @Value("${file.upload.allowed-types}")
    private String allowedTypes;
    
    public FileVO uploadCertificate(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        
        // 验证文件类型
        String contentType = file.getContentType();
        List<String> allowedTypeList = Arrays.asList(allowedTypes.split(","));
        if (!allowedTypeList.contains(contentType)) {
            throw new BusinessException("不支持的文件类型，仅支持：" + allowedTypes);
        }
        
        try {
            // 先读取文件字节（必须在 transferTo 之前）
            byte[] fileBytes = file.getBytes();
            
            // 生成存储路径
            String dateDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String fileName = UUID.randomUUID().toString() + getExtension(file.getOriginalFilename());
            String relativePath = dateDir + "/" + fileName;
            
            Path targetDir = Paths.get(uploadPath, dateDir);
            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }
            
            // 写入文件
            Path targetPath = Paths.get(uploadPath, relativePath);
            Files.write(targetPath, fileBytes);
            
            // 计算SHA256
            String sha256 = calculateSha256(fileBytes);
            
            // 保存文件记录
            SysFile sysFile = new SysFile();
            sysFile.setFileName(file.getOriginalFilename());
            sysFile.setStoragePath(relativePath);
            sysFile.setContentType(contentType);
            sysFile.setFileSize(file.getSize());
            sysFile.setSha256(sha256);
            sysFile.setUploaderUserId(SecurityUtils.getCurrentUserId());
            sysFile.setCreatedAt(LocalDateTime.now());
            fileMapper.insert(sysFile);
            
            FileVO vo = new FileVO();
            BeanUtils.copyProperties(sysFile, vo);
            return vo;
            
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException("文件上传失败");
        }
    }
    
    private String getExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int dotIndex = filename.lastIndexOf('.');
        return dotIndex >= 0 ? filename.substring(dotIndex) : "";
    }
    
    private String calculateSha256(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data);
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }
    
    public ResponseEntity<Resource> downloadFile(Long id) {
        SysFile sysFile = fileMapper.selectById(id);
        if (sysFile == null) {
            throw new BusinessException("文件不存在");
        }
        
        try {
            Path filePath = Paths.get(uploadPath, sysFile.getStoragePath());
            if (!Files.exists(filePath)) {
                throw new BusinessException("文件不存在");
            }
            
            Resource resource = new UrlResource(filePath.toUri());
            
            String contentType = sysFile.getContentType();
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            
            // 对文件名进行 URL 编码
            String encodedFileName = URLEncoder.encode(sysFile.getFileName(), StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "inline; filename*=UTF-8''" + encodedFileName)
                    .body(resource);
                    
        } catch (IOException e) {
            log.error("文件下载失败", e);
            throw new BusinessException("文件下载失败");
        }
    }
}
