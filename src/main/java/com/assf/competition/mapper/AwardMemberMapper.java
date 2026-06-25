package com.assf.competition.mapper;

import com.assf.competition.domain.entity.AwardMember;
import com.assf.competition.domain.vo.MemberVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AwardMemberMapper extends BaseMapper<AwardMember> {
    
    List<MemberVO> selectBySubmissionId(@Param("submissionId") Long submissionId);
}
