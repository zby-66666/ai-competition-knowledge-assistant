package com.assf.competition.ai.service;

import com.assf.competition.ai.domain.vo.AiChatResponse;
import com.assf.competition.ai.domain.vo.AiKnowledgeDocumentVO;
import com.assf.competition.ai.domain.vo.AiKnowledgeStatusVO;
import com.assf.competition.ai.domain.vo.AiSourceVO;
import com.assf.competition.exception.BusinessException;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.rag.query.Query;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatService {

    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of(".txt", ".pdf", ".docx");

    private final ResourceLoader resourceLoader;

    @Value("${ai.rag.ollama-base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${ai.rag.chat-model:qwen3:4b}")
    private String chatModelName;

    @Value("${ai.rag.embedding-model:bge-m3}")
    private String embeddingModelName;

    @Value("${ai.rag.knowledge-location:classpath:knowledge/competition-rules.txt}")
    private String knowledgeLocation;

    @Value("${ai.rag.upload-dir:Save uploaded file/ai-knowledge}")
    private String uploadDir;

    @Value("${ai.rag.max-results:3}")
    private int maxResults;

    @Value("${ai.rag.min-score:0.45}")
    private double minScore;

    private volatile ChatModel chatModel;
    private volatile EmbeddingModel embeddingModel;
    private volatile ContentRetriever contentRetriever;
    private volatile int segmentCount;
    private volatile int documentCount;

    public AiChatResponse chat(String question) {
        String trimmedQuestion = normalizeQuestion(question);
        ensureKnowledgeBaseReady();

        List<Content> contents = contentRetriever.retrieve(Query.from(trimmedQuestion));
        List<String> sourceTexts = contents.stream()
                .map(content -> content.textSegment().text())
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());

        if (sourceTexts.isEmpty()) {
            return new AiChatResponse(
                    "当前知识库中没有找到依据，请上传或补充竞赛规则文档后再提问。",
                    List.of(),
                    chatModelName
            );
        }

        String prompt = buildPrompt(trimmedQuestion, sourceTexts);
        String answer = removeThinking(chatModel.chat(prompt));

        List<AiSourceVO> sources = sourceTexts.stream()
                .map(AiSourceVO::new)
                .collect(Collectors.toList());

        return new AiChatResponse(answer, sources, chatModelName);
    }

    public synchronized AiKnowledgeStatusVO uploadKnowledgeDocument(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        String originalName = sanitizeFileName(file.getOriginalFilename());
        String extension = getExtension(originalName);
        if (!SUPPORTED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("仅支持 txt、pdf、docx 格式的知识文档");
        }

        try {
            Path uploadRoot = getUploadRoot();
            Files.createDirectories(uploadRoot);

            String storedName = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                    + "-"
                    + UUID.randomUUID()
                    + "-"
                    + originalName;
            Path target = uploadRoot.resolve(storedName).normalize();
            if (!target.startsWith(uploadRoot)) {
                throw new BusinessException("非法文件名");
            }
            file.transferTo(target);
            return reloadKnowledgeBase();
        } catch (IOException e) {
            log.error("AI knowledge document upload failed", e);
            throw new BusinessException("知识文档上传失败");
        }
    }

    public synchronized AiKnowledgeStatusVO deleteKnowledgeDocument(String fileName) {
        String safeName = sanitizeFileName(fileName);
        Path uploadRoot = getUploadRoot();
        Path target = uploadRoot.resolve(safeName).normalize();
        if (!target.startsWith(uploadRoot)) {
            throw new BusinessException("非法文件名");
        }
        try {
            Files.deleteIfExists(target);
            return reloadKnowledgeBase();
        } catch (IOException e) {
            log.error("AI knowledge document delete failed", e);
            throw new BusinessException("知识文档删除失败");
        }
    }

    public List<AiKnowledgeDocumentVO> listKnowledgeDocuments() {
        List<AiKnowledgeDocumentVO> documents = new ArrayList<>();
        documents.add(buildDefaultDocumentVO());

        Path uploadRoot = getUploadRoot();
        if (!Files.exists(uploadRoot)) {
            return documents;
        }

        try (Stream<Path> stream = Files.list(uploadRoot)) {
            documents.addAll(stream
                    .filter(Files::isRegularFile)
                    .filter(this::isSupportedDocument)
                    .sorted(Comparator.comparing(Path::getFileName))
                    .map(this::toUploadedDocumentVO)
                    .collect(Collectors.toList()));
            return documents;
        } catch (IOException e) {
            log.error("AI knowledge document list failed", e);
            throw new BusinessException("知识文档列表读取失败");
        }
    }

    public synchronized AiKnowledgeStatusVO reloadKnowledgeBase() {
        this.chatModel = null;
        this.embeddingModel = null;
        this.contentRetriever = null;
        this.segmentCount = 0;
        this.documentCount = 0;
        ensureKnowledgeBaseReady();
        return getKnowledgeStatus();
    }

    public AiKnowledgeStatusVO getKnowledgeStatus() {
        return new AiKnowledgeStatusVO(
                contentRetriever != null,
                segmentCount,
                documentCount,
                knowledgeLocation,
                chatModelName,
                embeddingModelName
        );
    }

    private String normalizeQuestion(String question) {
        if (!StringUtils.hasText(question)) {
            throw new BusinessException("问题不能为空");
        }
        String trimmed = question.trim();
        if (trimmed.length() > 500) {
            throw new BusinessException("问题不能超过500个字符");
        }
        return trimmed;
    }

    private void ensureKnowledgeBaseReady() {
        if (contentRetriever != null) {
            return;
        }
        synchronized (this) {
            if (contentRetriever != null) {
                return;
            }

            try {
                this.chatModel = buildChatModel();
                this.embeddingModel = buildEmbeddingModel();

                List<String> knowledgeTexts = loadAllKnowledgeTexts();
                List<TextSegment> segments = splitDocuments(knowledgeTexts);
                if (segments.isEmpty()) {
                    throw new BusinessException("知识库内容为空，请先上传竞赛规则文档");
                }

                List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
                EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
                embeddingStore.addAll(embeddings, segments);

                this.contentRetriever = EmbeddingStoreContentRetriever.builder()
                        .embeddingStore(embeddingStore)
                        .embeddingModel(embeddingModel)
                        .maxResults(maxResults)
                        .minScore(minScore)
                        .build();
                this.segmentCount = segments.size();
                this.documentCount = knowledgeTexts.size();
                log.info("AI knowledge base loaded, documents: {}, segments: {}", this.documentCount, this.segmentCount);
            } catch (BusinessException e) {
                throw e;
            } catch (Exception e) {
                log.error("AI knowledge base initialization failed", e);
                throw new BusinessException("AI知识库初始化失败，请确认Ollama已启动，且已拉取 " + chatModelName + " 和 " + embeddingModelName + " 模型");
            }
        }
    }

    private List<String> loadAllKnowledgeTexts() throws IOException {
        List<String> texts = new ArrayList<>();

        String defaultText = loadDefaultKnowledgeText();
        if (StringUtils.hasText(defaultText)) {
            texts.add(defaultText);
        }

        Path uploadRoot = getUploadRoot();
        if (Files.exists(uploadRoot)) {
            try (Stream<Path> stream = Files.list(uploadRoot)) {
                List<Path> files = stream
                        .filter(Files::isRegularFile)
                        .filter(this::isSupportedDocument)
                        .sorted(Comparator.comparing(Path::getFileName))
                        .collect(Collectors.toList());
                for (Path file : files) {
                    String parsed = parseUploadedDocument(file);
                    if (StringUtils.hasText(parsed)) {
                        texts.add(parsed);
                    }
                }
            }
        }

        return texts;
    }

    private String loadDefaultKnowledgeText() throws IOException {
        Resource resource = resourceLoader.getResource(knowledgeLocation);
        if (!resource.exists()) {
            return "";
        }
        try (InputStream inputStream = resource.getInputStream()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8).trim();
        }
    }

    private List<TextSegment> splitDocuments(List<String> knowledgeTexts) {
        DocumentSplitter splitter = DocumentSplitters.recursive(300, 40);
        List<TextSegment> segments = new ArrayList<>();
        for (String text : knowledgeTexts) {
            if (StringUtils.hasText(text)) {
                Document document = Document.from(text);
                segments.addAll(splitter.split(document));
            }
        }
        return segments;
    }

    private String parseUploadedDocument(Path file) throws IOException {
        String extension = getExtension(file.getFileName().toString());
        return switch (extension) {
            case ".txt" -> readTextFile(file);
            case ".pdf" -> readPdfFile(file);
            case ".docx" -> readDocxFile(file);
            default -> "";
        };
    }

    private String readTextFile(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        String text = new String(bytes, StandardCharsets.UTF_8);
        if (text.contains("\uFFFD")) {
            text = new String(bytes, Charset.forName("GBK"));
        }
        return text.trim();
    }

    private String readPdfFile(Path file) throws IOException {
        try (PDDocument document = PDDocument.load(file.toFile())) {
            return new PDFTextStripper().getText(document).trim();
        }
    }

    private String readDocxFile(Path file) throws IOException {
        StringBuilder text = new StringBuilder();
        try (InputStream inputStream = Files.newInputStream(file);
             XWPFDocument document = new XWPFDocument(inputStream)) {
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String paragraphText = paragraph.getText();
                if (StringUtils.hasText(paragraphText)) {
                    text.append(paragraphText).append("\n");
                }
            }
            for (XWPFTable table : document.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        String cellText = cell.getText();
                        if (StringUtils.hasText(cellText)) {
                            text.append(cellText).append("\n");
                        }
                    }
                }
            }
        }
        return text.toString().trim();
    }

    private ChatModel buildChatModel() {
        return OllamaChatModel.builder()
                .baseUrl(ollamaBaseUrl)
                .modelName(chatModelName)
                .temperature(0.2)
                .timeout(Duration.ofSeconds(120))
                .build();
    }

    private EmbeddingModel buildEmbeddingModel() {
        return OllamaEmbeddingModel.builder()
                .baseUrl(ollamaBaseUrl)
                .modelName(embeddingModelName)
                .timeout(Duration.ofSeconds(60))
                .build();
    }

    private String buildPrompt(String question, List<String> sourceTexts) {
        StringBuilder context = new StringBuilder();
        for (int i = 0; i < sourceTexts.size(); i++) {
            context.append("【资料").append(i + 1).append("】")
                    .append(sourceTexts.get(i))
                    .append("\n");
        }

        return """
                你是高校竞赛政策问答助手。
                请只根据【参考资料】回答用户问题，不要编造资料中没有的信息。
                如果参考资料中没有答案，请回答“当前知识库中没有找到依据”。
                回答要简洁、准确，并说明依据来自参考资料。

                【参考资料】
                %s
                【用户问题】
                %s
                """.formatted(context, question);
    }

    private String removeThinking(String answer) {
        if (!StringUtils.hasText(answer)) {
            return "当前知识库中没有找到依据。";
        }
        return answer.replaceAll("(?s)<think>.*?</think>", "").trim();
    }

    private AiKnowledgeDocumentVO buildDefaultDocumentVO() {
        return new AiKnowledgeDocumentVO(
                "competition-rules.txt",
                "BUILT_IN",
                ".txt",
                0,
                null
        );
    }

    private AiKnowledgeDocumentVO toUploadedDocumentVO(Path file) {
        try {
            return new AiKnowledgeDocumentVO(
                    file.getFileName().toString(),
                    "UPLOADED",
                    getExtension(file.getFileName().toString()),
                    Files.size(file),
                    LocalDateTime.ofInstant(Instant.ofEpochMilli(Files.getLastModifiedTime(file).toMillis()), ZoneId.systemDefault())
            );
        } catch (IOException e) {
            throw new BusinessException("知识文档信息读取失败");
        }
    }

    private Path getUploadRoot() {
        return Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    private boolean isSupportedDocument(Path file) {
        return SUPPORTED_EXTENSIONS.contains(getExtension(file.getFileName().toString()));
    }

    private String sanitizeFileName(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            throw new BusinessException("文件名不能为空");
        }
        return Paths.get(fileName).getFileName().toString()
                .replaceAll("[\\\\/:*?\"<>|]", "_")
                .trim();
    }

    private String getExtension(String filename) {
        if (!StringUtils.hasText(filename)) {
            return "";
        }
        int index = filename.lastIndexOf('.');
        return index >= 0 ? filename.substring(index).toLowerCase(Locale.ROOT) : "";
    }
}