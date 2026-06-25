package com.assf.competition.controller;

import com.assf.competition.common.Result;
import com.assf.competition.domain.vo.FileVO;
import com.assf.competition.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "文件上传")
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {
    
    private final FileService fileService;
    
    @Operation(summary = "上传证书文件")
    @PostMapping("/certificates")
    public Result<FileVO> uploadCertificate(@RequestParam("file") MultipartFile file) {
        return Result.success(fileService.uploadCertificate(file));
    }
    
    @Operation(summary = "下载/预览文件")
    @GetMapping("/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) {
        return fileService.downloadFile(id);
    }
}
