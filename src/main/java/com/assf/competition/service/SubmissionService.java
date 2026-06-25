package com.assf.competition.service;

import com.assf.competition.common.enums.ReviewAction;
import com.assf.competition.common.enums.SubmissionStatus;
import com.assf.competition.config.TeamConfig;
import com.assf.competition.domain.dto.MemberDTO;
import com.assf.competition.domain.dto.SubmissionDTO;
import com.assf.competition.domain.entity.*;
import com.assf.competition.domain.vo.FileVO;
import com.assf.competition.domain.vo.MemberVO;
import com.assf.competition.domain.vo.SubmissionVO;
import com.assf.competition.exception.BusinessException;
import com.assf.competition.exception.ForbiddenException;
import com.assf.competition.mapper.*;
import com.assf.competition.security.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SubmissionService {
    
    private final AwardSubmissionMapper submissionMapper;
    private final AwardMemberMapper memberMapper;
    private final ReviewRecordMapper reviewRecordMapper;
    private final CompetitionYearMapper competitionYearMapper;
    private final CompetitionMapper competitionMapper;
    private final SysFileMapper fileMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    private final TeamConfig teamConfig;
    
    public List<SubmissionVO> getMySubmissions() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<SubmissionVO> list = submissionMapper.selectByLeaderUserId(userId);
        list.forEach(vo -> {
            fillStatusDesc(vo);
            fillCertificateFile(vo);
            fillMembers(vo);
        });
        return list;
    }
    
    public SubmissionVO getSubmissionDetail(Long id) {
        SubmissionVO vo = submissionMapper.selectSubmissionDetail(id);
        if (vo == null) {
            throw new BusinessException("申报不存在");
        }
        
        String role = SecurityUtils.getCurrentRole();
        Long userId = SecurityUtils.getCurrentUserId();
        if ("STUDENT".equals(role) && !vo.getLeaderStudentUserId().equals(userId)) {
            throw new ForbiddenException("无权查看该申报");
        }
        
        fillStatusDesc(vo);
        fillMembers(vo);
        fillCertificateFile(vo);
        
        return vo;
    }
    
    /**
     * 创建申报（草稿）
     * 策略：每个学生每个年度竞赛最多保留1条草稿，已有草稿则更新
     */
    @Transactional(rollbackFor = Exception.class)
    public Long createSubmission(SubmissionDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();

        boolean external = isExternalSubmission(dto);
        CompetitionYear cy = null;
        if (!external) {
            if (dto.getCompetitionYearId() == null) {
                throw new BusinessException("年度竞赛ID不能为空");
            }
            cy = competitionYearMapper.selectById(dto.getCompetitionYearId());
        }
        if (cy == null) {
            if (!external) {
                throw new BusinessException("年度竞赛不存在");
            }
            validateExternalCompetition(dto);
        }

        // 检查是否已有草稿，有则更新
        if (!external) {
            List<AwardSubmission> existingDrafts = submissionMapper.selectList(
                new LambdaQueryWrapper<AwardSubmission>()
                    .eq(AwardSubmission::getCompetitionYearId, dto.getCompetitionYearId())
                    .eq(AwardSubmission::getLeaderStudentUserId, userId)
                    .eq(AwardSubmission::getStatus, SubmissionStatus.DRAFT.getCode())
                    .orderByDesc(AwardSubmission::getUpdatedAt, AwardSubmission::getId)
            );
            AwardSubmission existingDraft = existingDrafts.isEmpty() ? null : existingDrafts.get(0);

            if (existingDraft != null) {
                // 更新现有草稿
                dto.setId(existingDraft.getId());
                updateSubmissionInternal(existingDraft.getId(), dto, cy, userId);
                return existingDraft.getId();
            }
        }

        // 创建新草稿
        AwardSubmission submission = new AwardSubmission();
        submission.setCompetitionYearId(external ? null : dto.getCompetitionYearId());
        submission.setSourceType(external ? "EXTERNAL" : "CATALOG");
        submission.setExternalCompetitionName(trimToNull(dto.getExternalCompetitionName()));
        submission.setExternalCompetitionDescription(trimToNull(dto.getExternalCompetitionDescription()));
        submission.setExternalCompetitionYear(dto.getExternalCompetitionYear());
        submission.setExternalFormType(dto.getExternalFormType());
        submission.setExternalAuditStatus(external ? 0 : 0);
        submission.setLeaderStudentUserId(userId);
        submission.setWorkName(dto.getWorkName());
        submission.setAwardTime(dto.getAwardTime());
        submission.setAwardCategory(dto.getAwardCategory());
        submission.setAwardLevel(dto.getAwardLevel());
        submission.setAwardAmount(dto.getAwardAmount());
        submission.setGuidanceTeacherName(dto.getGuidanceTeacherName());
        submission.setGuidanceTeacherCollege(dto.getGuidanceTeacherCollege());
        submission.setCertificateFileId(dto.getCertificateFileId());
        submission.setSubmissionNote(dto.getSubmissionNote());
        submission.setCertificateNo(dto.getCertificateNo());
        submission.setStatus(SubmissionStatus.DRAFT.getCode());
        submission.setCreatedAt(LocalDateTime.now());
        submission.setUpdatedAt(LocalDateTime.now());
        submissionMapper.insert(submission);
        
        // 保存成员
        saveMembers(submission.getId(), dto.getMembers(), external ? dto.getExternalFormType() : cy.getFormType(), userId, false);
        
        return submission.getId();
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void updateSubmission(Long id, SubmissionDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        AwardSubmission submission = submissionMapper.selectById(id);
        if (submission == null) {
            throw new BusinessException("申报不存在");
        }
        
        if (!submission.getLeaderStudentUserId().equals(userId)) {
            throw new ForbiddenException("无权编辑该申报");
        }
        
        if (submission.getStatus() != SubmissionStatus.DRAFT.getCode() && 
            submission.getStatus() != SubmissionStatus.REJECTED.getCode()) {
            throw new BusinessException("当前状态不允许编辑");
        }
        
        CompetitionYear cy = null;
        if (!"EXTERNAL".equalsIgnoreCase(submission.getSourceType())) {
            cy = competitionYearMapper.selectById(submission.getCompetitionYearId());
        } else {
            validateExternalCompetition(dto);
        }
        updateSubmissionInternal(id, dto, cy, userId);
    }
    
    private void updateSubmissionInternal(Long id, SubmissionDTO dto, CompetitionYear cy, Long userId) {
        AwardSubmission submission = submissionMapper.selectById(id);

        boolean external = "EXTERNAL".equalsIgnoreCase(submission.getSourceType()) || isExternalSubmission(dto);
        if (external) {
            validateExternalCompetition(dto);
            submission.setSourceType("EXTERNAL");
            submission.setCompetitionYearId(null);
            submission.setExternalCompetitionName(trimToNull(dto.getExternalCompetitionName()));
            submission.setExternalCompetitionDescription(trimToNull(dto.getExternalCompetitionDescription()));
            submission.setExternalCompetitionYear(dto.getExternalCompetitionYear());
            submission.setExternalFormType(dto.getExternalFormType());
            submission.setExternalAuditStatus(submission.getExternalAuditStatus() != null ? submission.getExternalAuditStatus() : 0);
        }
        
        submission.setWorkName(dto.getWorkName());
        submission.setAwardTime(dto.getAwardTime());
        submission.setAwardCategory(dto.getAwardCategory());
        submission.setAwardLevel(dto.getAwardLevel());
        submission.setAwardAmount(dto.getAwardAmount());
        submission.setGuidanceTeacherName(dto.getGuidanceTeacherName());
        submission.setGuidanceTeacherCollege(dto.getGuidanceTeacherCollege());
        submission.setCertificateFileId(dto.getCertificateFileId());
        submission.setSubmissionNote(dto.getSubmissionNote());
        submission.setCertificateNo(dto.getCertificateNo());
        submission.setUpdatedAt(LocalDateTime.now());
        submissionMapper.updateById(submission);
        
        // 删除旧成员，重新插入
        memberMapper.delete(new LambdaQueryWrapper<AwardMember>()
                .eq(AwardMember::getSubmissionId, id));
        
        saveMembers(id, dto.getMembers(), external ? dto.getExternalFormType() : (cy != null ? cy.getFormType() : 1), userId, false);
    }
    
    /**
     * 提交申报
     * 校验：
     * 1. 证书编号唯一性（A1）
     * 2. 同一学生同一年度竞赛重复提交拦截（A2）
     * 3. 团队成员一致性规则（B）
     */
    @Transactional(rollbackFor = Exception.class)
    public void submitSubmission(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        AwardSubmission submission = submissionMapper.selectById(id);
        if (submission == null) {
            throw new BusinessException("申报不存在");
        }
        
        if (!submission.getLeaderStudentUserId().equals(userId)) {
            throw new ForbiddenException("无权提交该申报");
        }
        
        if (submission.getStatus() != SubmissionStatus.DRAFT.getCode() && 
            submission.getStatus() != SubmissionStatus.REJECTED.getCode()) {
            throw new BusinessException("当前状态不允许提交");
        }
        
        boolean external = "EXTERNAL".equalsIgnoreCase(submission.getSourceType());
        CompetitionYear cy = null;
        Integer formType;
        if (external) {
            validateExternalSubmissionEntity(submission);
            formType = submission.getExternalFormType();
        } else {
            cy = competitionYearMapper.selectById(submission.getCompetitionYearId());
            if (cy == null) {
                throw new BusinessException("年度竞赛不存在");
            }
            if (!cy.getIsOpen()) {
                throw new BusinessException("该竞赛未开放申报");
            }
            LocalDateTime now = LocalDateTime.now();
            if (cy.getApplyStartAt() != null && now.isBefore(cy.getApplyStartAt())) {
                throw new BusinessException("申报尚未开始");
            }
            if (cy.getApplyEndAt() != null && now.isAfter(cy.getApplyEndAt())) {
                throw new BusinessException("申报已截止");
            }

            // ========== A2: 重复提交拦截 ==========
            Long existingCount = submissionMapper.selectCount(
                new LambdaQueryWrapper<AwardSubmission>()
                    .eq(AwardSubmission::getCompetitionYearId, submission.getCompetitionYearId())
                    .ne(AwardSubmission::getId, id)
                    .eq(AwardSubmission::getLeaderStudentUserId, userId)
                    .in(AwardSubmission::getStatus,
                        SubmissionStatus.SUBMITTED.getCode(),
                        SubmissionStatus.APPROVED.getCode())
            );
            if (existingCount > 0) {
                throw new BusinessException(40003, "同一年度竞赛已存在已提交或已通过的记录，请勿重复提交");
            }
            formType = cy.getFormType();
        }

        // ========== A1: 证书编号唯一性校验 ==========
        if (StringUtils.hasText(submission.getCertificateNo())) {
            LambdaQueryWrapper<AwardSubmission> wrapper = new LambdaQueryWrapper<AwardSubmission>()
                    .eq(AwardSubmission::getCertificateNo, submission.getCertificateNo())
                    .ne(AwardSubmission::getId, id);
            if (external) {
                wrapper.eq(AwardSubmission::getExternalCompetitionName, submission.getExternalCompetitionName())
                        .eq(AwardSubmission::getExternalCompetitionYear, submission.getExternalCompetitionYear());
            } else {
                wrapper.eq(AwardSubmission::getCompetitionYearId, submission.getCompetitionYearId());
            }
            if (submissionMapper.selectCount(wrapper) > 0) {
                throw new BusinessException(40002, "证书编号已存在，请检查是否重复提交");
            }
        }
        
        // ========== B: 团队成员校验 ==========
        if (formType != null && formType == 2) {
            List<AwardMember> members = memberMapper.selectList(
                new LambdaQueryWrapper<AwardMember>()
                    .eq(AwardMember::getSubmissionId, id)
                    .orderByAsc(AwardMember::getId)
            );
            validateTeamMembers(members);
            validateMembersNotJoinedSameProject(submission, members);
        } else {
            validateMembersNotJoinedSameProject(submission, List.of(createLeaderMemberForValidation(userId)));
        }
        
        // 更新状态为已提交
        submission.setStatus(SubmissionStatus.SUBMITTED.getCode());
        if (external) {
            submission.setExternalAuditStatus(1);
            submission.setExternalAuditComment(null);
            submission.setExternalAuditorUserId(null);
            submission.setExternalAuditedAt(null);
        }
        submission.setSubmittedAt(LocalDateTime.now());
        submission.setUpdatedAt(LocalDateTime.now());
        submission.setReviewerUserId(null);
        submission.setReviewComment(null);
        submission.setReviewedAt(null);
        submissionMapper.updateById(submission);
        
        auditLogService.log("SUBMISSION", "SUBMIT", "AwardSubmission", id, null);
    }

    public IPage<SubmissionVO> getExternalAuditSubmissions(int current, int size, Integer auditStatus, String keyword) {
        Page<SubmissionVO> page = new Page<>(current, size);
        IPage<SubmissionVO> result = submissionMapper.selectExternalAuditSubmissions(page, auditStatus, keyword);
        result.getRecords().forEach(vo -> {
            fillStatusDesc(vo);
            fillCertificateFile(vo);
            fillMembers(vo);
        });
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public void approveExternalSubmission(Long id, String comment) {
        Long adminUserId = SecurityUtils.getCurrentUserId();
        AwardSubmission submission = getPendingExternalSubmission(id);

        Long competitionId = ensureCompetition(submission.getExternalCompetitionName(), submission.getExternalCompetitionDescription());
        Long competitionYearId = ensureCompetitionYear(competitionId, submission.getExternalCompetitionYear(), submission.getExternalFormType());

        submission.setCompetitionYearId(competitionYearId);
        submission.setStatus(SubmissionStatus.APPROVED.getCode());
        submission.setReviewerUserId(adminUserId);
        submission.setReviewComment(comment);
        submission.setReviewedAt(LocalDateTime.now());
        submission.setExternalAuditStatus(2);
        submission.setExternalAuditComment(comment);
        submission.setExternalAuditorUserId(adminUserId);
        submission.setExternalAuditedAt(LocalDateTime.now());
        submission.setUpdatedAt(LocalDateTime.now());
        submissionMapper.updateById(submission);

        notificationService.send(submission.getLeaderStudentUserId(), "系统外奖项审核通过",
                "您的系统外奖项申报【" + submission.getExternalCompetitionName() + "】已通过管理员审核，并已纳入系统竞赛目录。",
                "SUBMISSION", id);
        auditLogService.log("SUBMISSION", "APPROVE_EXTERNAL", "AwardSubmission", id, null);
    }

    @Transactional(rollbackFor = Exception.class)
    public void rejectExternalSubmission(Long id, String comment) {
        Long adminUserId = SecurityUtils.getCurrentUserId();
        AwardSubmission submission = getPendingExternalSubmission(id);

        submission.setStatus(SubmissionStatus.REJECTED.getCode());
        submission.setReviewerUserId(adminUserId);
        submission.setReviewComment(comment);
        submission.setReviewedAt(LocalDateTime.now());
        submission.setExternalAuditStatus(3);
        submission.setExternalAuditComment(comment);
        submission.setExternalAuditorUserId(adminUserId);
        submission.setExternalAuditedAt(LocalDateTime.now());
        submission.setUpdatedAt(LocalDateTime.now());
        submissionMapper.updateById(submission);

        notificationService.send(submission.getLeaderStudentUserId(), "系统外奖项审核驳回",
                "您的系统外奖项申报【" + submission.getExternalCompetitionName() + "】已被驳回。" +
                        (StringUtils.hasText(comment) ? "原因：" + comment : ""),
                "SUBMISSION", id);
        auditLogService.log("SUBMISSION", "REJECT_EXTERNAL", "AwardSubmission", id, null);
    }
    
    /**
     * 团队成员校验（优化B）
     * 规则：
     * 1. 人数范围：至少2人，最多N人（配置项）
     * 2. 队长必须是第一位成员
     * 3. 成员学院必须与队长一致
     * 4. 学号不可重复且必填
     */
    private void validateTeamMembers(List<AwardMember> members) {
        if (members == null || members.isEmpty()) {
            throw new BusinessException("团队成员不能为空");
        }
        
        int minMembers = teamConfig.getMinMembers();
        int maxMembers = teamConfig.getMaxMembers();
        
        // 1. 人数校验
        if (members.size() < minMembers) {
            throw new BusinessException(String.format("团队人数至少%d人（含队长）", minMembers));
        }
        if (members.size() > maxMembers) {
            throw new BusinessException(String.format("团队人数最多%d人（含队长）", maxMembers));
        }
        
        // 2. 队长必须是第一位
        AwardMember first = members.get(0);
        if (!Boolean.TRUE.equals(first.getIsLeader())) {
            throw new BusinessException("队长必须是第一位成员");
        }
        
        // 获取队长学院
        String leaderCollege = first.getCollege();
        if (!StringUtils.hasText(leaderCollege)) {
            throw new BusinessException("队长学院不能为空");
        }
        
        // 3. 学号不可重复 & 学院一致性
        Set<String> studentNos = new HashSet<>();
        int leaderCount = 0;
        
        for (int i = 0; i < members.size(); i++) {
            AwardMember m = members.get(i);
            
            // 学号必填
            if (!StringUtils.hasText(m.getStudentNo())) {
                throw new BusinessException(String.format("第%d位成员学号不能为空", i + 1));
            }
            
            // 姓名必填
            if (!StringUtils.hasText(m.getName())) {
                throw new BusinessException(String.format("第%d位成员姓名不能为空", i + 1));
            }
            
            // 学号不可重复
            if (!studentNos.add(m.getStudentNo())) {
                throw new BusinessException("成员学号重复：" + m.getStudentNo());
            }
            
            // 学院必填
            if (!StringUtils.hasText(m.getCollege())) {
                throw new BusinessException(String.format("第%d位成员学院不能为空", i + 1));
            }
            
            // 学院一致性（与队长一致）
            if (!leaderCollege.equals(m.getCollege())) {
                throw new BusinessException(String.format("成员【%s】学院必须与队长一致（%s）", m.getName(), leaderCollege));
            }
            
            if (Boolean.TRUE.equals(m.getIsLeader())) {
                leaderCount++;
            }
        }
        
        // 只能有一个队长
        if (leaderCount != 1) {
            throw new BusinessException("必须有且只有一个队长");
        }
    }
    
    /**
     * 保存团队成员
     * @param validateOnSave 是否在保存时校验（提交时校验，草稿保存时不强制校验）
     */
    private void saveMembers(Long submissionId, List<MemberDTO> members, Integer formType, Long userId, boolean validateOnSave) {
        // 个人赛：自动创建队长记录
        if (formType == null || formType == 1) {
            createLeaderMember(submissionId, userId);
            return;
        }
        
        // 团队赛
        if (members == null || members.isEmpty()) {
            createLeaderMember(submissionId, userId);
            return;
        }
        
        // 基础校验（草稿也做）
        Set<String> studentNos = new HashSet<>();
        boolean hasLeader = false;
        
        for (MemberDTO m : members) {
            if (StringUtils.hasText(m.getStudentNo())) {
                if (!studentNos.add(m.getStudentNo())) {
                    throw new BusinessException("成员学号不能重复：" + m.getStudentNo());
                }
            }
            if (Boolean.TRUE.equals(m.getIsLeader())) {
                hasLeader = true;
            }
        }
        
        // 如果没有队长，自动补齐
        if (!hasLeader) {
            createLeaderMember(submissionId, userId);
        }
        
        // 保存成员
        for (MemberDTO m : members) {
            StudentProfile profile = resolveMemberProfile(m, userId);
            AwardMember member = new AwardMember();
            member.setSubmissionId(submissionId);
            member.setStudentUserId(profile.getUserId());
            member.setStudentNo(profile.getStudentNo());
            member.setName(profile.getName());
            member.setCollege(profile.getCollege());
            member.setMajor(profile.getMajor());
            member.setIsLeader(Boolean.TRUE.equals(m.getIsLeader()));
            member.setCreatedAt(LocalDateTime.now());
            memberMapper.insert(member);
        }
    }

    private StudentProfile resolveMemberProfile(MemberDTO member, Long currentUserId) {
        StudentProfile profile;
        if (Boolean.TRUE.equals(member.getIsLeader())) {
            profile = studentProfileMapper.selectOne(new LambdaQueryWrapper<StudentProfile>()
                    .eq(StudentProfile::getUserId, currentUserId)
                    .last("limit 1"));
        } else {
            if (!StringUtils.hasText(member.getStudentNo())) {
                throw new BusinessException("团队成员学号不能为空");
            }
            profile = studentProfileMapper.selectOne(new LambdaQueryWrapper<StudentProfile>()
                    .eq(StudentProfile::getStudentNo, member.getStudentNo().trim())
                    .last("limit 1"));
        }
        if (profile == null || profile.getUserId() == null) {
            throw new BusinessException("团队成员学号 " + member.getStudentNo() + " 未注册，不能添加为成员");
        }
        return profile;
    }
    
    private void createLeaderMember(Long submissionId, Long userId) {
        StudentProfile profile = studentProfileMapper.selectOne(
                new LambdaQueryWrapper<StudentProfile>().eq(StudentProfile::getUserId, userId));
        
        AwardMember leader = new AwardMember();
        leader.setSubmissionId(submissionId);
        leader.setStudentUserId(userId);
        leader.setIsLeader(true);
        leader.setCreatedAt(LocalDateTime.now());
        
        if (profile != null) {
            leader.setStudentNo(profile.getStudentNo());
            leader.setName(profile.getName());
            leader.setCollege(profile.getCollege());
            leader.setMajor(profile.getMajor());
        }
        
        memberMapper.insert(leader);
    }

    private AwardMember createLeaderMemberForValidation(Long userId) {
        StudentProfile profile = studentProfileMapper.selectOne(
                new LambdaQueryWrapper<StudentProfile>().eq(StudentProfile::getUserId, userId));
        AwardMember leader = new AwardMember();
        leader.setStudentUserId(userId);
        leader.setIsLeader(true);
        if (profile != null) {
            leader.setStudentNo(profile.getStudentNo());
            leader.setName(profile.getName());
            leader.setCollege(profile.getCollege());
            leader.setMajor(profile.getMajor());
        }
        return leader;
    }

    private void validateMembersNotJoinedSameProject(AwardSubmission currentSubmission, List<AwardMember> currentMembers) {
        if (currentMembers == null || currentMembers.isEmpty()) {
            return;
        }

        Set<Long> userIds = currentMembers.stream()
                .map(AwardMember::getStudentUserId)
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());
        Set<String> studentNos = currentMembers.stream()
                .map(AwardMember::getStudentNo)
                .filter(StringUtils::hasText)
                .collect(java.util.stream.Collectors.toSet());
        if (userIds.isEmpty() && studentNos.isEmpty()) {
            return;
        }

        LambdaQueryWrapper<AwardSubmission> submissionWrapper = new LambdaQueryWrapper<AwardSubmission>()
                .ne(AwardSubmission::getId, currentSubmission.getId())
                .in(AwardSubmission::getStatus,
                        SubmissionStatus.SUBMITTED.getCode(),
                        SubmissionStatus.APPROVED.getCode());

        boolean external = "EXTERNAL".equalsIgnoreCase(currentSubmission.getSourceType());
        if (external) {
            submissionWrapper.eq(AwardSubmission::getSourceType, "EXTERNAL")
                    .eq(AwardSubmission::getExternalCompetitionName, currentSubmission.getExternalCompetitionName())
                    .eq(AwardSubmission::getExternalCompetitionYear, currentSubmission.getExternalCompetitionYear());
        } else {
            submissionWrapper.eq(AwardSubmission::getCompetitionYearId, currentSubmission.getCompetitionYearId());
        }

        List<AwardSubmission> submitted = submissionMapper.selectList(submissionWrapper);
        for (AwardSubmission submittedSubmission : submitted) {
            boolean leaderDuplicated = userIds.contains(submittedSubmission.getLeaderStudentUserId());
            List<AwardMember> submittedMembers = memberMapper.selectList(new LambdaQueryWrapper<AwardMember>()
                    .eq(AwardMember::getSubmissionId, submittedSubmission.getId()));
            Optional<AwardMember> duplicatedMember = submittedMembers.stream()
                    .filter(member -> (member.getStudentUserId() != null && userIds.contains(member.getStudentUserId()))
                            || (StringUtils.hasText(member.getStudentNo()) && studentNos.contains(member.getStudentNo())))
                    .findFirst();

            if (leaderDuplicated || duplicatedMember.isPresent()) {
                String name = duplicatedMember.map(AwardMember::getName).orElse("该学生");
                throw new BusinessException(40003, name + "已作为队长或成员申报过该项目，不能重复申报");
            }
        }
    }
    
    // ========== 审核端方法 ==========
    
    public IPage<SubmissionVO> getReviewerSubmissions(int current, int size, Integer status, Integer year) {
        return getReviewerSubmissions(current, size, status, year, null);
    }
    
    public IPage<SubmissionVO> getReviewerSubmissions(int current, int size, Integer status, Integer year, Long competitionYearId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<SubmissionVO> page = new Page<>(current, size);
        IPage<SubmissionVO> result = submissionMapper.selectReviewerSubmissions(page, userId, status, year, competitionYearId);
        result.getRecords().forEach(vo -> {
            fillStatusDesc(vo);
            fillCertificateFile(vo);
            fillMembers(vo);
        });
        return result;
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void approveSubmission(Long id, String comment) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        AwardSubmission submission = submissionMapper.selectById(id);
        if (submission == null) {
            throw new BusinessException("申报不存在");
        }
        
        CompetitionYear cy = competitionYearMapper.selectById(submission.getCompetitionYearId());
        if (cy == null || !cy.getReviewTeacherUserId().equals(userId)) {
            throw new ForbiddenException("无权审核该申报");
        }
        
        if (submission.getStatus() != SubmissionStatus.SUBMITTED.getCode()) {
            throw new BusinessException("当前状态不允许审核");
        }
        
        submission.setStatus(SubmissionStatus.APPROVED.getCode());
        submission.setReviewerUserId(userId);
        submission.setReviewComment(comment);
        submission.setReviewedAt(LocalDateTime.now());
        submission.setUpdatedAt(LocalDateTime.now());
        submissionMapper.updateById(submission);
        
        ReviewRecord record = new ReviewRecord();
        record.setSubmissionId(id);
        record.setReviewerUserId(userId);
        record.setAction(ReviewAction.APPROVE.getCode());
        record.setComment(comment);
        record.setCreatedAt(LocalDateTime.now());
        reviewRecordMapper.insert(record);
        
        SubmissionVO vo = submissionMapper.selectSubmissionDetail(id);
        String competitionName = vo != null ? vo.getCompetitionName() : "竞赛";
        String content = String.format("您的申报【%s】已通过审核。%s", 
                submission.getWorkName() != null ? submission.getWorkName() : competitionName,
                comment != null ? "审核意见：" + comment : "");
        notificationService.send(submission.getLeaderStudentUserId(), "申报审核结果", content, "SUBMISSION", id);
        
        auditLogService.log("SUBMISSION", "APPROVE", "AwardSubmission", id, null);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void rejectSubmission(Long id, String comment) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        AwardSubmission submission = submissionMapper.selectById(id);
        if (submission == null) {
            throw new BusinessException("申报不存在");
        }
        
        CompetitionYear cy = competitionYearMapper.selectById(submission.getCompetitionYearId());
        if (cy == null || !cy.getReviewTeacherUserId().equals(userId)) {
            throw new ForbiddenException("无权审核该申报");
        }
        
        if (submission.getStatus() != SubmissionStatus.SUBMITTED.getCode()) {
            throw new BusinessException("当前状态不允许审核");
        }
        
        submission.setStatus(SubmissionStatus.REJECTED.getCode());
        submission.setReviewerUserId(userId);
        submission.setReviewComment(comment);
        submission.setReviewedAt(LocalDateTime.now());
        submission.setUpdatedAt(LocalDateTime.now());
        submissionMapper.updateById(submission);
        
        ReviewRecord record = new ReviewRecord();
        record.setSubmissionId(id);
        record.setReviewerUserId(userId);
        record.setAction(ReviewAction.REJECT.getCode());
        record.setComment(comment);
        record.setCreatedAt(LocalDateTime.now());
        reviewRecordMapper.insert(record);
        
        SubmissionVO vo = submissionMapper.selectSubmissionDetail(id);
        String competitionName = vo != null ? vo.getCompetitionName() : "竞赛";
        String content = String.format("您的申报【%s】已被驳回。%s", 
                submission.getWorkName() != null ? submission.getWorkName() : competitionName,
                comment != null ? "驳回原因：" + comment : "请修改后重新提交。");
        notificationService.send(submission.getLeaderStudentUserId(), "申报审核结果", content, "SUBMISSION", id);
        
        auditLogService.log("SUBMISSION", "REJECT", "AwardSubmission", id, null);
    }
    
    // ========== 删除和撤回 ==========
    
    @Transactional(rollbackFor = Exception.class)
    public void deleteSubmission(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        AwardSubmission submission = submissionMapper.selectById(id);
        if (submission == null) {
            throw new BusinessException("申报不存在");
        }
        
        if (!submission.getLeaderStudentUserId().equals(userId)) {
            throw new ForbiddenException("无权删除该申报");
        }
        
        if (submission.getStatus() != SubmissionStatus.DRAFT.getCode()) {
            throw new BusinessException("只有草稿状态可以删除");
        }
        
        memberMapper.delete(new LambdaQueryWrapper<AwardMember>()
                .eq(AwardMember::getSubmissionId, id));
        
        submissionMapper.deleteById(id);
        
        auditLogService.log("SUBMISSION", "DELETE", "AwardSubmission", id, null);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void withdrawSubmission(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        AwardSubmission submission = submissionMapper.selectById(id);
        if (submission == null) {
            throw new BusinessException("申报不存在");
        }
        
        if (!submission.getLeaderStudentUserId().equals(userId)) {
            throw new ForbiddenException("无权撤回该申报");
        }
        
        if (submission.getStatus() != SubmissionStatus.SUBMITTED.getCode()) {
            throw new BusinessException("只有待审核状态可以撤回");
        }
        
        submission.setStatus(SubmissionStatus.DRAFT.getCode());
        submission.setSubmittedAt(null);
        submission.setReviewerUserId(null);
        submission.setReviewComment(null);
        submission.setReviewedAt(null);
        submission.setUpdatedAt(LocalDateTime.now());
        submissionMapper.updateById(submission);
        
        auditLogService.log("SUBMISSION", "WITHDRAW", "AwardSubmission", id, null);
    }

    private boolean isExternalSubmission(SubmissionDTO dto) {
        return "EXTERNAL".equalsIgnoreCase(dto.getSourceType()) || dto.getCompetitionYearId() == null;
    }

    private void validateExternalCompetition(SubmissionDTO dto) {
        if (!StringUtils.hasText(dto.getExternalCompetitionName())) {
            throw new BusinessException("系统外竞赛名称不能为空");
        }
        if (dto.getExternalCompetitionYear() == null) {
            throw new BusinessException("系统外竞赛年度不能为空");
        }
        if (dto.getExternalFormType() == null || (dto.getExternalFormType() != 1 && dto.getExternalFormType() != 2)) {
            throw new BusinessException("系统外竞赛形式必须是个人赛或团队赛");
        }
        if (!StringUtils.hasText(dto.getSubmissionNote())) {
            throw new BusinessException("系统外获奖申报请补充说明，便于管理员验证真实性");
        }
    }

    private void validateExternalSubmissionEntity(AwardSubmission submission) {
        if (!StringUtils.hasText(submission.getExternalCompetitionName())) {
            throw new BusinessException("系统外竞赛名称不能为空");
        }
        if (submission.getExternalCompetitionYear() == null) {
            throw new BusinessException("系统外竞赛年度不能为空");
        }
        if (submission.getExternalFormType() == null || (submission.getExternalFormType() != 1 && submission.getExternalFormType() != 2)) {
            throw new BusinessException("系统外竞赛形式必须是个人赛或团队赛");
        }
        if (!StringUtils.hasText(submission.getSubmissionNote())) {
            throw new BusinessException("系统外获奖申报请补充说明，便于管理员验证真实性");
        }
    }

    private AwardSubmission getPendingExternalSubmission(Long id) {
        AwardSubmission submission = submissionMapper.selectById(id);
        if (submission == null) {
            throw new BusinessException("申报不存在");
        }
        if (!"EXTERNAL".equalsIgnoreCase(submission.getSourceType())) {
            throw new BusinessException("该申报不是系统外奖项申报");
        }
        if (!Objects.equals(submission.getExternalAuditStatus(), 1)) {
            throw new BusinessException("当前状态不允许审核");
        }
        if (submission.getStatus() != SubmissionStatus.SUBMITTED.getCode()) {
            throw new BusinessException("当前申报状态不允许审核");
        }
        validateExternalSubmissionEntity(submission);
        return submission;
    }

    private Long ensureCompetition(String name, String description) {
        Competition existing = competitionMapper.selectOne(new LambdaQueryWrapper<Competition>()
                .eq(Competition::getName, name)
                .last("limit 1"));
        if (existing != null) {
            return existing.getId();
        }

        Competition competition = new Competition();
        competition.setName(name);
        competition.setDescription(description);
        competition.setCreatedAt(LocalDateTime.now());
        competition.setUpdatedAt(LocalDateTime.now());
        competitionMapper.insert(competition);
        return competition.getId();
    }

    private Long ensureCompetitionYear(Long competitionId, Integer year, Integer formType) {
        CompetitionYear existing = competitionYearMapper.selectOne(new LambdaQueryWrapper<CompetitionYear>()
                .eq(CompetitionYear::getCompetitionId, competitionId)
                .eq(CompetitionYear::getYear, year)
                .last("limit 1"));
        if (existing != null) {
            return existing.getId();
        }

        CompetitionYear cy = new CompetitionYear();
        cy.setCompetitionId(competitionId);
        cy.setYear(year);
        cy.setFormType(formType);
        cy.setIsOpen(false);
        cy.setRemark("由学生系统外奖项申报审核通过后自动纳入目录");
        cy.setCreatedAt(LocalDateTime.now());
        cy.setUpdatedAt(LocalDateTime.now());
        competitionYearMapper.insert(cy);
        return cy.getId();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
    
    // ========== 辅助方法 ==========
    
    private void fillStatusDesc(SubmissionVO vo) {
        if (vo.getStatus() != null) {
            SubmissionStatus status = SubmissionStatus.fromCode(vo.getStatus());
            vo.setStatusDesc(status != null ? status.getDesc() : "未知");
        }
    }
    
    private void fillCertificateFile(SubmissionVO vo) {
        if (vo.getCertificateFileId() != null) {
            SysFile file = fileMapper.selectById(vo.getCertificateFileId());
            if (file != null) {
                FileVO fileVO = new FileVO();
                BeanUtils.copyProperties(file, fileVO);
                vo.setCertificateFile(fileVO);
            }
        }
    }
    
    private void fillMembers(SubmissionVO vo) {
        List<MemberVO> members = memberMapper.selectBySubmissionId(vo.getId());
        vo.setMembers(members);
    }
}
