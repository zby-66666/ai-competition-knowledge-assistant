package com.assf.competition.service;

import com.assf.competition.common.PageResult;
import com.assf.competition.common.enums.FormType;
import com.assf.competition.domain.dto.CompetitionYearDTO;
import com.assf.competition.domain.entity.AwardSubmission;
import com.assf.competition.domain.entity.CompetitionYear;
import com.assf.competition.domain.vo.CompetitionYearVO;
import com.assf.competition.domain.vo.ReviewerCompetitionYearVO;
import com.assf.competition.exception.BusinessException;
import com.assf.competition.mapper.AwardSubmissionMapper;
import com.assf.competition.mapper.CompetitionYearMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompetitionYearService {
    
    private final CompetitionYearMapper competitionYearMapper;
    private final AwardSubmissionMapper awardSubmissionMapper;
    
    public PageResult<CompetitionYearVO> getCompetitionYearPage(int current, int size,
                                                                 Long competitionId, Integer year) {
        Page<CompetitionYearVO> page = new Page<>(current, size);
        var result = competitionYearMapper.selectCompetitionYearPage(page, competitionId, year);
        result.getRecords().forEach(this::fillFormTypeDesc);
        return PageResult.of(result);
    }
    
    public CompetitionYearVO getCompetitionYearById(Long id) {
        CompetitionYearVO vo = competitionYearMapper.selectCompetitionYearById(id);
        if (vo == null) {
            throw new BusinessException("年度竞赛不存在");
        }
        fillFormTypeDesc(vo);
        return vo;
    }
    
    public void createCompetitionYear(CompetitionYearDTO dto) {
        // 创建时校验必填字段
        if (dto.getCompetitionId() == null) {
            throw new BusinessException("竞赛ID不能为空");
        }
        if (dto.getYear() == null) {
            throw new BusinessException("年度不能为空");
        }
        if (dto.getFormType() == null) {
            throw new BusinessException("参赛形式不能为空");
        }
        if (dto.getReviewTeacherUserId() == null) {
            throw new BusinessException("审核教师不能为空");
        }

        validateApplyTimeRange(dto.getIsOpen(), dto.getApplyStartAt(), dto.getApplyEndAt());

        // 检查同一竞赛同一年度是否已存在
        if (competitionYearMapper.selectCount(new LambdaQueryWrapper<CompetitionYear>()
                .eq(CompetitionYear::getCompetitionId, dto.getCompetitionId())
                .eq(CompetitionYear::getYear, dto.getYear())) > 0) {
            throw new BusinessException("该竞赛在该年度已发布");
        }
        
        CompetitionYear entity = new CompetitionYear();
        entity.setCompetitionId(dto.getCompetitionId());
        entity.setYear(dto.getYear());
        entity.setFormType(dto.getFormType());
        entity.setIsOpen(dto.getIsOpen() != null ? dto.getIsOpen() : false);
        entity.setApplyStartAt(dto.getApplyStartAt());
        entity.setApplyEndAt(dto.getApplyEndAt());
        entity.setReviewTeacherUserId(dto.getReviewTeacherUserId());
        entity.setRemark(dto.getRemark());
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        competitionYearMapper.insert(entity);
    }
    
    public void updateCompetitionYear(Long id, CompetitionYearDTO dto) {
        CompetitionYear entity = competitionYearMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("年度竞赛不存在");
        }
        
        boolean clearApplyTime = Boolean.TRUE.equals(dto.getClearApplyTime());
        Boolean effectiveOpen = dto.getIsOpen() != null ? dto.getIsOpen() : entity.getIsOpen();
        LocalDateTime effectiveStartAt = clearApplyTime
                ? null
                : (dto.getApplyStartAt() != null ? dto.getApplyStartAt() : entity.getApplyStartAt());
        LocalDateTime effectiveEndAt = clearApplyTime
                ? null
                : (dto.getApplyEndAt() != null ? dto.getApplyEndAt() : entity.getApplyEndAt());
        validateApplyTimeRange(effectiveOpen, effectiveStartAt, effectiveEndAt);

        // 只更新传入的非空字段
        Long newCompetitionId = dto.getCompetitionId() != null ? dto.getCompetitionId() : entity.getCompetitionId();
        Integer newYear = dto.getYear() != null ? dto.getYear() : entity.getYear();
        
        // 检查同一竞赛同一年度是否已存在（排除自身）
        if (!entity.getCompetitionId().equals(newCompetitionId) || 
            !entity.getYear().equals(newYear)) {
            if (competitionYearMapper.selectCount(new LambdaQueryWrapper<CompetitionYear>()
                    .eq(CompetitionYear::getCompetitionId, newCompetitionId)
                    .eq(CompetitionYear::getYear, newYear)) > 0) {
                throw new BusinessException("该竞赛在该年度已发布");
            }
        }
        
        // 只更新非空字段
        if (dto.getCompetitionId() != null) {
            entity.setCompetitionId(dto.getCompetitionId());
        }
        if (dto.getYear() != null) {
            entity.setYear(dto.getYear());
        }
        if (dto.getFormType() != null) {
            entity.setFormType(dto.getFormType());
        }
        if (dto.getIsOpen() != null) {
            entity.setIsOpen(dto.getIsOpen());
        }
        if (clearApplyTime) {
            entity.setApplyStartAt(null);
            entity.setApplyEndAt(null);
        } else {
            if (dto.getApplyStartAt() != null) {
                entity.setApplyStartAt(dto.getApplyStartAt());
            }
            if (dto.getApplyEndAt() != null) {
                entity.setApplyEndAt(dto.getApplyEndAt());
            }
        }
        if (dto.getReviewTeacherUserId() != null) {
            entity.setReviewTeacherUserId(dto.getReviewTeacherUserId());
        }
        if (dto.getRemark() != null) {
            entity.setRemark(dto.getRemark());
        }
        entity.setUpdatedAt(LocalDateTime.now());
        competitionYearMapper.updateById(entity);
    }
    
    @Transactional
    public void deleteCompetitionYear(Long id) {
        CompetitionYear entity = competitionYearMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("年度竞赛不存在");
        }

        // 先删除相关的申报记录
        awardSubmissionMapper.delete(new LambdaQueryWrapper<AwardSubmission>()
                .eq(AwardSubmission::getCompetitionYearId, id));

        competitionYearMapper.deleteById(id);
    }
    
    public List<CompetitionYearVO> getOpenCompetitionYears(Integer year) {
        List<CompetitionYearVO> list = competitionYearMapper.selectOpenCompetitionYears(year);
        list.forEach(this::fillFormTypeDesc);
        return list;
    }
    
    public List<CompetitionYearVO> getByReviewTeacher(Long reviewTeacherUserId) {
        List<CompetitionYearVO> list = competitionYearMapper.selectByReviewTeacher(reviewTeacherUserId);
        list.forEach(this::fillFormTypeDesc);
        return list;
    }
    
    /**
     * 获取审核教师负责的竞赛年度（带统计数据）
     */
    public List<ReviewerCompetitionYearVO> getByReviewTeacherWithStats(Long reviewTeacherUserId) {
        List<ReviewerCompetitionYearVO> list = competitionYearMapper.selectByReviewTeacherWithStats(reviewTeacherUserId);
        list.forEach(vo -> {
            if (vo.getFormType() != null) {
                vo.setFormTypeDesc(vo.getFormType() == 1 ? FormType.INDIVIDUAL.getDesc() : FormType.TEAM.getDesc());
            }
        });
        return list;
    }

    private void validateApplyTimeRange(Boolean isOpen, LocalDateTime applyStartAt, LocalDateTime applyEndAt) {
        if ((applyStartAt == null) != (applyEndAt == null)) {
            throw new BusinessException("申报开始时间和结束时间必须同时填写");
        }
        if (Boolean.TRUE.equals(isOpen) && (applyStartAt == null || applyEndAt == null)) {
            throw new BusinessException("开放申报时必须填写申报时间");
        }
        if (applyStartAt != null && applyEndAt != null && applyEndAt.isBefore(applyStartAt)) {
            throw new BusinessException("申报结束时间必须在开始时间之后");
        }
    }
    
    private void fillFormTypeDesc(CompetitionYearVO vo) {
        if (vo.getFormType() != null) {
            vo.setFormTypeDesc(vo.getFormType() == 1 ? FormType.INDIVIDUAL.getDesc() : FormType.TEAM.getDesc());
        }
    }
}
