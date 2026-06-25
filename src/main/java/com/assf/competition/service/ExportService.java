package com.assf.competition.service;

import com.alibaba.excel.EasyExcel;
import com.assf.competition.domain.dto.AwardQueryDTO;
import com.assf.competition.domain.dto.ExportRowDTO;
import com.assf.competition.domain.dto.StudentAwardDetailExportRow;
import com.assf.competition.domain.entity.AwardMember;
import com.assf.competition.domain.vo.AwardSummaryVO;
import com.assf.competition.domain.vo.CompetitionYearOptionVO;
import com.assf.competition.domain.vo.CompetitionYearVO;
import com.assf.competition.domain.vo.ExportSubmissionVO;
import com.assf.competition.domain.vo.StudentAwardDetailVO;
import com.assf.competition.exception.BusinessException;
import com.assf.competition.exception.ForbiddenException;
import com.assf.competition.mapper.AwardMemberMapper;
import com.assf.competition.mapper.AwardSubmissionMapper;
import com.assf.competition.mapper.CompetitionYearMapper;
import com.assf.competition.security.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExportService {

    private final CompetitionYearMapper competitionYearMapper;
    private final AwardSubmissionMapper submissionMapper;
    private final AwardMemberMapper memberMapper;
    private final AuditLogService auditLogService;

    // 需要合并的列索引：序号、学院、竞赛名称、竞赛形式、作品名称、指导教师、获奖时间、获奖类别、获奖等级、证书
    // 注意：获奖金额(15)不合并，每人单独显示平分后的金额
    private static final int[] MERGE_COLUMNS = { 0, 1, 7, 8, 9, 10, 11, 12, 13, 14, 16 };

    /**
     * 管理端导出获奖汇总（简单版，不展开成员）
     */
    public void exportAwards(AwardQueryDTO query, HttpServletResponse response) {
        try {
            // 查询数据
            List<AwardSummaryVO> list = submissionMapper.selectAwardSummaryList(query);

            // 生成文件名
            String fileName = String.format("获奖汇总_%s.xlsx",
                    LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition",
                    "attachment;filename*=UTF-8''" + encodedFileName);
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");

            // 写出Excel
            EasyExcel.write(response.getOutputStream(), AwardSummaryVO.class)
                    .sheet("获奖汇总")
                    .doWrite(list);

            // 记录审计日志
            auditLogService.log("AWARD", "EXPORT", "AwardSummary", null,
                    Map.of("count", list.size()));
        } catch (IOException e) {
            log.error("导出失败", e);
            throw new BusinessException("导出失败");
        }
    }

    /**
     * 获取当前审核教师负责的竞赛年度选项
     */
    public List<CompetitionYearOptionVO> getReviewerCompetitionYearOptions() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<CompetitionYearVO> list = competitionYearMapper.selectByReviewTeacher(userId);

        return list.stream().map(vo -> {
            CompetitionYearOptionVO option = new CompetitionYearOptionVO();
            option.setCompetitionYearId(vo.getId());
            option.setYear(vo.getYear());
            option.setCompetitionName(vo.getCompetitionName());
            option.setApplyStartAt(vo.getApplyStartAt());
            option.setApplyEndAt(vo.getApplyEndAt());
            return option;
        }).collect(Collectors.toList());
    }

    /**
     * 导出Excel（带纵向合并单元格）
     */
    public void exportSubmissions(HttpServletResponse response,
            List<Long> competitionYearIds,
            Integer status,
            String keyword) throws IOException {
        Long userId = SecurityUtils.getCurrentUserId();

        // 参数校验
        if (competitionYearIds == null || competitionYearIds.isEmpty()) {
            throw new BusinessException("请选择要导出的比赛");
        }

        // 权限校验：检查所有 competitionYearId 是否属于当前审核教师
        List<CompetitionYearVO> myCompetitions = competitionYearMapper.selectByReviewTeacher(userId);
        Set<Long> myCompetitionYearIds = myCompetitions.stream()
                .map(CompetitionYearVO::getId)
                .collect(Collectors.toSet());

        for (Long cyId : competitionYearIds) {
            if (!myCompetitionYearIds.contains(cyId)) {
                throw new ForbiddenException("无权导出该比赛数据：" + cyId);
            }
        }

        // 查询申报数据
        List<ExportSubmissionVO> submissions = submissionMapper.selectForExport(
                competitionYearIds, status, keyword);

        // 批量查询成员
        List<Long> submissionIds = submissions.stream()
                .map(ExportSubmissionVO::getId)
                .collect(Collectors.toList());

        Map<Long, List<AwardMember>> memberMap = new HashMap<>();
        if (!submissionIds.isEmpty()) {
            List<AwardMember> allMembers = memberMapper.selectList(
                    new LambdaQueryWrapper<AwardMember>()
                            .in(AwardMember::getSubmissionId, submissionIds)
                            .orderByDesc(AwardMember::getIsLeader)
                            .orderByAsc(AwardMember::getId));
            memberMap = allMembers.stream()
                    .collect(Collectors.groupingBy(AwardMember::getSubmissionId));
        }

        // 组装导出数据，同时记录每个 submission 的行范围（用于合并）
        List<ExportRowDTO> rows = new ArrayList<>();
        List<int[]> mergeRanges = new ArrayList<>(); // [startRow, endRow, memberCount]
        int seqNum = 1; // 序号（按 submission 递增，不是按行）
        int currentExcelRow = 1; // Excel 行号（从1开始，0是表头）

        for (ExportSubmissionVO sub : submissions) {
            List<AwardMember> members = memberMap.getOrDefault(sub.getId(), Collections.emptyList());
            int memberCount = members.isEmpty() ? 1 : members.size();

            // 判断竞赛形式
            String competitionForm = memberCount > 1 ? "团队" : "个人";

            int startRow = currentExcelRow;

            if (members.isEmpty()) {
                // 无成员，使用队长信息
                ExportRowDTO row = buildRow(seqNum, sub, null, competitionForm, 1);
                rows.add(row);
                currentExcelRow++;
            } else {
                // 按成员展开行（序号相同），金额按人头平分
                for (AwardMember member : members) {
                    ExportRowDTO row = buildRow(seqNum, sub, member, competitionForm, memberCount);
                    rows.add(row);
                    currentExcelRow++;
                }
            }

            int endRow = currentExcelRow - 1;

            // 记录需要合并的行范围（仅团队赛需要合并）
            if (memberCount > 1) {
                mergeRanges.add(new int[] { startRow, endRow, memberCount });
            }

            seqNum++;
        }

        // 生成文件名
        String fileName = String.format("获奖数据导出_%d个比赛_%s.xlsx",
                competitionYearIds.size(),
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition",
                "attachment;filename*=UTF-8''" + encodedFileName);
        response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");

        // 写出Excel（带合并单元格处理）
        EasyExcel.write(response.getOutputStream(), ExportRowDTO.class)
                .registerWriteHandler(new MergeCellWriteHandler(mergeRanges))
                .sheet("获奖数据")
                .doWrite(rows);

        // 记录审计日志
        auditLogService.log("SUBMISSION", "EXPORT", "AwardSubmission", null,
                Map.of("competitionYearIds", competitionYearIds, "rowCount", rows.size()));
    }

    /**
     * 自定义合并单元格处理器（使用 RowWriteHandler 在写入完成后处理）
     */
    private static class MergeCellWriteHandler implements com.alibaba.excel.write.handler.WorkbookWriteHandler {

        private final List<int[]> mergeRanges;

        public MergeCellWriteHandler(List<int[]> mergeRanges) {
            this.mergeRanges = mergeRanges;
        }

        @Override
        public void afterWorkbookDispose(
                com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder writeWorkbookHolder) {
            // 在工作簿写入完成后执行合并
            Sheet sheet = writeWorkbookHolder.getWorkbook().getSheetAt(0);

            for (int[] range : mergeRanges) {
                int startRow = range[0]; // Excel 数据行（从1开始，0是表头）
                int endRow = range[1];

                if (startRow >= endRow) {
                    continue; // 只有一行，不需要合并
                }

                // 对需要合并的列执行合并
                for (int col : MERGE_COLUMNS) {
                    try {
                        CellRangeAddress cellRange = new CellRangeAddress(startRow, endRow, col, col);
                        sheet.addMergedRegion(cellRange);
                    } catch (Exception e) {
                        // 忽略合并错误（可能是重复合并）
                    }
                }
            }
        }
    }

    /**
     * 构建导出行
     * 
     * @param memberCount 成员总数，用于计算平分金额
     */
    private ExportRowDTO buildRow(int seqNum, ExportSubmissionVO sub, AwardMember member,
            String competitionForm, int memberCount) {
        ExportRowDTO row = new ExportRowDTO();
        row.setRowNum(seqNum);

        // 学院信息（团队共用队长学院）
        row.setCollege(sub.getLeaderCollege());

        // 成员个人信息
        if (member != null) {
            row.setMajor(notEmpty(member.getMajor()) ? member.getMajor() : sub.getLeaderMajor());
            row.setStudentNo(member.getStudentNo());
            row.setStudentName(member.getName());

            // 身份证号和银行卡号留空，导出后由学生自行填写
            row.setIdCardNo("");
            row.setBankCardNo("");
        } else {
            row.setMajor(sub.getLeaderMajor());
            row.setStudentNo(sub.getLeaderStudentNo());
            row.setStudentName(sub.getLeaderName());
            // 身份证号和银行卡号留空，导出后由学生自行填写
            row.setIdCardNo("");
            row.setBankCardNo("");
        }

        // 竞赛信息（团队共用）
        row.setCompetitionName(sub.getCompetitionName());
        row.setCompetitionForm(competitionForm);
        row.setWorkName(sub.getWorkName());
        row.setGuidanceTeacherName(sub.getGuidanceTeacherName());
        row.setGuidanceTeacherCollege(sub.getGuidanceTeacherCollege());

        // 获奖信息
        row.setAwardTime(sub.getAwardTime() != null
                ? sub.getAwardTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                : "");
        row.setAwardCategory(sub.getAwardCategory());
        row.setAwardLevel(sub.getAwardLevel());

        // 获奖金额：按人头平分
        if (sub.getAwardAmount() != null && memberCount > 0) {
            java.math.BigDecimal perPersonAmount = sub.getAwardAmount()
                    .divide(java.math.BigDecimal.valueOf(memberCount), 2, java.math.RoundingMode.HALF_UP);
            row.setAwardAmount(perPersonAmount.toString());
        } else {
            row.setAwardAmount("");
        }

        // 证书文件（防止公式注入）
        row.setCertificateFile(sanitize(sub.getCertificateFileName()));

        return row;
    }

    /**
     * 防止Excel公式注入
     */
    private String sanitize(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        // 以 =, +, -, @ 开头的字符串加单引号前缀
        if (value.startsWith("=") || value.startsWith("+") ||
                value.startsWith("-") || value.startsWith("@")) {
            return "'" + value;
        }
        return value;
    }

    private boolean notEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    public void exportStudentAwardDetails(Long studentUserId,
                                          Integer year,
                                          Integer startYear,
                                          Integer endYear,
                                          HttpServletResponse response) {
        try {
            List<StudentAwardDetailVO> details = submissionMapper.selectStudentAwardDetails(studentUserId, year, startYear, endYear);
            List<StudentAwardDetailExportRow> rows = details.stream().map(item -> {
                StudentAwardDetailExportRow row = new StudentAwardDetailExportRow();
                row.setStudentNo(item.getStudentNo());
                row.setStudentName(item.getStudentName());
                row.setCollege(item.getCollege());
                row.setMajor(item.getMajor());
                row.setCompetitionName(item.getCompetitionName());
                row.setYear(item.getYear());
                row.setWorkName(item.getWorkName());
                row.setAwardTime(item.getAwardTime() != null ? item.getAwardTime().format(DateTimeFormatter.ISO_DATE) : "");
                row.setAwardCategory(item.getAwardCategory());
                row.setAwardLevel(item.getAwardLevel());
                row.setAwardAmount(item.getAwardAmount() != null ? item.getAwardAmount().toPlainString() : "");
                row.setStatusDesc(item.getStatusDesc());
                return row;
            }).collect(Collectors.toList());

            String fileName = String.format("学生获奖明细_%s.xlsx",
                    LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + encodedFileName);
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");

            EasyExcel.write(response.getOutputStream(), StudentAwardDetailExportRow.class)
                    .sheet("学生获奖明细")
                    .doWrite(rows);

            Map<String, Object> detail = new HashMap<>();
            detail.put("count", rows.size());
            detail.put("year", year);
            detail.put("startYear", startYear);
            detail.put("endYear", endYear);
            auditLogService.log("AWARD", "EXPORT_STUDENT_DETAIL", "AwardSubmission", studentUserId, detail);
        } catch (IOException e) {
            log.error("导出学生获奖明细失败", e);
            throw new BusinessException("导出失败");
        }
    }
}
