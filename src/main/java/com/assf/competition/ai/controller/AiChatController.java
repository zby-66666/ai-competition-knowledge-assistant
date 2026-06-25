package com.assf.competition.ai.controller;

import com.assf.competition.ai.domain.dto.AiChatRequest;
import com.assf.competition.ai.domain.vo.AiChatResponse;
import com.assf.competition.ai.domain.vo.AiKnowledgeDocumentVO;
import com.assf.competition.ai.domain.vo.AiKnowledgeStatusVO;
import com.assf.competition.ai.service.AiChatService;
import com.assf.competition.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "AI竞赛知识助手")
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;

    @Operation(summary = "竞赛规则问答")
    @PostMapping("/chat")
    public Result<AiChatResponse> chat(@Valid @RequestBody AiChatRequest request) {
        return Result.success(aiChatService.chat(request.getQuestion()));
    }

    @Operation(summary = "查看知识库状态")
    @GetMapping("/knowledge/status")
    public Result<AiKnowledgeStatusVO> getKnowledgeStatus() {
        return Result.success(aiChatService.getKnowledgeStatus());
    }

    @Operation(summary = "上传知识文档")
    @PostMapping("/knowledge/upload")
    public Result<AiKnowledgeStatusVO> uploadKnowledgeDocument(@RequestParam("file") MultipartFile file) {
        return Result.success(aiChatService.uploadKnowledgeDocument(file));
    }

    @Operation(summary = "查看知识文档列表")
    @GetMapping("/knowledge/documents")
    public Result<List<AiKnowledgeDocumentVO>> listKnowledgeDocuments() {
        return Result.success(aiChatService.listKnowledgeDocuments());
    }

    @Operation(summary = "删除上传的知识文档")
    @DeleteMapping("/knowledge/documents")
    public Result<AiKnowledgeStatusVO> deleteKnowledgeDocument(@RequestParam String fileName) {
        return Result.success(aiChatService.deleteKnowledgeDocument(fileName));
    }

    @Operation(summary = "重新加载知识库")
    @PostMapping("/knowledge/reload")
    public Result<AiKnowledgeStatusVO> reloadKnowledgeBase() {
        return Result.success(aiChatService.reloadKnowledgeBase());
    }
}