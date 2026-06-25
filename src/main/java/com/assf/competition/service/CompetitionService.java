package com.assf.competition.service;

import com.assf.competition.common.PageResult;
import com.assf.competition.domain.dto.CompetitionDTO;
import com.assf.competition.domain.entity.Competition;
import com.assf.competition.domain.entity.CompetitionYear;
import com.assf.competition.domain.vo.CompetitionVO;
import com.assf.competition.exception.BusinessException;
import com.assf.competition.mapper.AwardMemberMapper;
import com.assf.competition.mapper.AwardSubmissionMapper;
import com.assf.competition.mapper.CompetitionMapper;
import com.assf.competition.mapper.CompetitionYearMapper;
import com.assf.competition.mapper.ReviewRecordMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompetitionService {
    
    private final CompetitionMapper competitionMapper;
    private final CompetitionYearMapper competitionYearMapper;
    private final AwardSubmissionMapper awardSubmissionMapper;
    private final AwardMemberMapper awardMemberMapper;
    private final ReviewRecordMapper reviewRecordMapper;
    
    public PageResult<CompetitionVO> getCompetitionPage(int current, int size, String name) {
        Page<Competition> page = new Page<>(current, size);
        LambdaQueryWrapper<Competition> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Competition::getName, name);
        }
        wrapper.orderByDesc(Competition::getCreatedAt);
        
        Page<Competition> result = competitionMapper.selectPage(page, wrapper);
        
        List<CompetitionVO> voList = result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        
        Page<CompetitionVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(voList);
        
        return PageResult.of(voPage);
    }
    
    public List<CompetitionVO> getAllCompetitions() {
        return competitionMapper.selectList(
                new LambdaQueryWrapper<Competition>().orderByDesc(Competition::getCreatedAt))
                .stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }
    
    public CompetitionVO getCompetitionById(Long id) {
        Competition competition = competitionMapper.selectById(id);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }
        return toVO(competition);
    }
    
    public void createCompetition(CompetitionDTO dto) {
        // 检查名称是否重复
        if (competitionMapper.selectCount(new LambdaQueryWrapper<Competition>()
                .eq(Competition::getName, dto.getName())) > 0) {
            throw new BusinessException("竞赛名称已存在");
        }
        
        Competition competition = new Competition();
        competition.setName(dto.getName());
        competition.setDescription(dto.getDescription());
        competition.setCreatedAt(LocalDateTime.now());
        competition.setUpdatedAt(LocalDateTime.now());
        competitionMapper.insert(competition);
    }
    
    public void updateCompetition(Long id, CompetitionDTO dto) {
        Competition competition = competitionMapper.selectById(id);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }
        
        // 检查名称是否被其他竞赛使用
        if (!competition.getName().equals(dto.getName())) {
            if (competitionMapper.selectCount(new LambdaQueryWrapper<Competition>()
                    .eq(Competition::getName, dto.getName())) > 0) {
                throw new BusinessException("竞赛名称已存在");
            }
        }
        
        competition.setName(dto.getName());
        competition.setDescription(dto.getDescription());
        competition.setUpdatedAt(LocalDateTime.now());
        competitionMapper.updateById(competition);
    }
    
    @Transactional
    public void deleteCompetition(Long id) {
        Competition competition = competitionMapper.selectById(id);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }
        
        // 1. 查出该竞赛下所有年度记录的 id
        List<Long> yearIds = competitionYearMapper.selectList(
                new LambdaQueryWrapper<CompetitionYear>()
                        .select(CompetitionYear::getId)
                        .eq(CompetitionYear::getCompetitionId, id)
        ).stream().map(CompetitionYear::getId).collect(Collectors.toList());
        
        if (!yearIds.isEmpty()) {
            // 2. 查出这些年度下所有申报记录的 id
            List<Long> submissionIds = awardSubmissionMapper.selectList(
                    new LambdaQueryWrapper<com.assf.competition.domain.entity.AwardSubmission>()
                            .select(com.assf.competition.domain.entity.AwardSubmission::getId)
                            .in(com.assf.competition.domain.entity.AwardSubmission::getCompetitionYearId, yearIds)
            ).stream().map(com.assf.competition.domain.entity.AwardSubmission::getId).collect(Collectors.toList());
            
            if (!submissionIds.isEmpty()) {
                // 3. 删除审核记录
                reviewRecordMapper.delete(
                        new LambdaQueryWrapper<com.assf.competition.domain.entity.ReviewRecord>()
                                .in(com.assf.competition.domain.entity.ReviewRecord::getSubmissionId, submissionIds));
                // 4. 删除获奖成员
                awardMemberMapper.delete(
                        new LambdaQueryWrapper<com.assf.competition.domain.entity.AwardMember>()
                                .in(com.assf.competition.domain.entity.AwardMember::getSubmissionId, submissionIds));
                // 5. 删除获奖申报
                awardSubmissionMapper.deleteBatchIds(submissionIds);
            }
            
            // 6. 删除年度竞赛
            competitionYearMapper.deleteBatchIds(yearIds);
        }
        
        // 7. 最后删除竞赛本身
        competitionMapper.deleteById(id);
    }
    
    private CompetitionVO toVO(Competition entity) {
        CompetitionVO vo = new CompetitionVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
