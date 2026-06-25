package com.assf.competition.service;

import com.assf.competition.domain.dto.CollegeDTO;
import com.assf.competition.domain.dto.GuidanceTeacherDTO;
import com.assf.competition.domain.dto.MajorDTO;
import com.assf.competition.domain.entity.SysCollege;
import com.assf.competition.domain.entity.SysGuidanceTeacher;
import com.assf.competition.domain.entity.SysMajor;
import com.assf.competition.domain.vo.CollegeVO;
import com.assf.competition.domain.vo.GuidanceTeacherVO;
import com.assf.competition.domain.vo.MajorVO;
import com.assf.competition.exception.BusinessException;
import com.assf.competition.mapper.SysCollegeMapper;
import com.assf.competition.mapper.SysGuidanceTeacherMapper;
import com.assf.competition.mapper.SysMajorMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AcademicService {

    private final SysCollegeMapper sysCollegeMapper;
    private final SysMajorMapper sysMajorMapper;
    private final SysGuidanceTeacherMapper sysGuidanceTeacherMapper;

    public List<CollegeVO> getCollegeTree(boolean includeDisabled) {
        LambdaQueryWrapper<SysCollege> collegeWrapper = new LambdaQueryWrapper<SysCollege>()
                .orderByAsc(SysCollege::getSort)
                .orderByAsc(SysCollege::getId);
        if (!includeDisabled) {
            collegeWrapper.eq(SysCollege::getEnabled, true);
        }
        List<SysCollege> colleges = sysCollegeMapper.selectList(collegeWrapper);
        if (colleges.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> collegeIds = colleges.stream().map(SysCollege::getId).toList();
        LambdaQueryWrapper<SysMajor> majorWrapper = new LambdaQueryWrapper<SysMajor>()
                .in(SysMajor::getCollegeId, collegeIds)
                .orderByAsc(SysMajor::getSort)
                .orderByAsc(SysMajor::getId);
        if (!includeDisabled) {
            majorWrapper.eq(SysMajor::getEnabled, true);
        }
        List<SysMajor> majors = sysMajorMapper.selectList(majorWrapper);
        Map<Long, List<SysMajor>> majorMap = majors.stream()
                .collect(Collectors.groupingBy(SysMajor::getCollegeId, LinkedHashMap::new, Collectors.toList()));

        return colleges.stream().map(college -> {
            CollegeVO vo = new CollegeVO();
            vo.setId(college.getId());
            vo.setCollegeName(college.getCollegeName());
            vo.setSort(college.getSort());
            vo.setEnabled(college.getEnabled());
            List<MajorVO> majorVos = majorMap.getOrDefault(college.getId(), List.of()).stream().map(this::toMajorVO).toList();
            vo.setMajors(majorVos);
            return vo;
        }).toList();
    }

    public List<GuidanceTeacherVO> getGuidanceTeachers(boolean includeDisabled) {
        LambdaQueryWrapper<SysGuidanceTeacher> wrapper = new LambdaQueryWrapper<SysGuidanceTeacher>()
                .orderByAsc(SysGuidanceTeacher::getSort)
                .orderByAsc(SysGuidanceTeacher::getId);
        if (!includeDisabled) {
            wrapper.eq(SysGuidanceTeacher::getEnabled, true);
        }
        return sysGuidanceTeacherMapper.selectList(wrapper).stream()
                .map(this::toGuidanceTeacherVO)
                .toList();
    }

    @Transactional
    public void createGuidanceTeacher(GuidanceTeacherDTO dto) {
        String teacherName = dto.getTeacherName().trim();
        String college = dto.getCollege().trim();
        ensureGuidanceTeacherUnique(teacherName, college, null);

        SysGuidanceTeacher teacher = new SysGuidanceTeacher();
        teacher.setTeacherName(teacherName);
        teacher.setCollege(college);
        teacher.setSort(dto.getSort());
        teacher.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        teacher.setCreatedAt(LocalDateTime.now());
        teacher.setUpdatedAt(LocalDateTime.now());
        sysGuidanceTeacherMapper.insert(teacher);
    }

    @Transactional
    public void updateGuidanceTeacher(Long id, GuidanceTeacherDTO dto) {
        SysGuidanceTeacher teacher = getGuidanceTeacherEntity(id);
        String teacherName = dto.getTeacherName().trim();
        String college = dto.getCollege().trim();
        ensureGuidanceTeacherUnique(teacherName, college, id);

        teacher.setTeacherName(teacherName);
        teacher.setCollege(college);
        teacher.setSort(dto.getSort());
        teacher.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        teacher.setUpdatedAt(LocalDateTime.now());
        sysGuidanceTeacherMapper.updateById(teacher);
    }

    @Transactional
    public void deleteGuidanceTeacher(Long id) {
        getGuidanceTeacherEntity(id);
        sysGuidanceTeacherMapper.deleteById(id);
    }

    @Transactional
    public void createCollege(CollegeDTO dto) {
        String collegeName = dto.getCollegeName().trim();
        ensureCollegeNameUnique(collegeName, null);

        SysCollege college = new SysCollege();
        college.setCollegeName(collegeName);
        college.setSort(dto.getSort());
        college.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        college.setCreatedAt(LocalDateTime.now());
        college.setUpdatedAt(LocalDateTime.now());
        sysCollegeMapper.insert(college);
    }

    @Transactional
    public void updateCollege(Long id, CollegeDTO dto) {
        SysCollege college = getCollegeEntity(id);
        String collegeName = dto.getCollegeName().trim();
        ensureCollegeNameUnique(collegeName, id);

        college.setCollegeName(collegeName);
        college.setSort(dto.getSort());
        college.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        college.setUpdatedAt(LocalDateTime.now());
        sysCollegeMapper.updateById(college);
    }

    @Transactional
    public void deleteCollege(Long id) {
        SysCollege college = getCollegeEntity(id);
        Long majorCount = sysMajorMapper.selectCount(new LambdaQueryWrapper<SysMajor>()
                .eq(SysMajor::getCollegeId, id));
        if (majorCount > 0) {
            throw new BusinessException("请先删除该学院下的专业");
        }
        sysCollegeMapper.deleteById(id);
    }

    @Transactional
    public void createMajor(MajorDTO dto) {
        SysCollege college = getCollegeEntity(dto.getCollegeId());
        String majorName = dto.getMajorName().trim();
        ensureMajorNameUnique(college.getId(), majorName, null);

        SysMajor major = new SysMajor();
        major.setCollegeId(college.getId());
        major.setMajorName(majorName);
        major.setSort(dto.getSort());
        major.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        major.setCreatedAt(LocalDateTime.now());
        major.setUpdatedAt(LocalDateTime.now());
        sysMajorMapper.insert(major);
    }

    @Transactional
    public void updateMajor(Long id, MajorDTO dto) {
        SysMajor major = getMajorEntity(id);
        SysCollege college = getCollegeEntity(dto.getCollegeId());
        String majorName = dto.getMajorName().trim();
        ensureMajorNameUnique(college.getId(), majorName, id);

        major.setCollegeId(college.getId());
        major.setMajorName(majorName);
        major.setSort(dto.getSort());
        major.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        major.setUpdatedAt(LocalDateTime.now());
        sysMajorMapper.updateById(major);
    }

    @Transactional
    public void deleteMajor(Long id) {
        getMajorEntity(id);
        sysMajorMapper.deleteById(id);
    }

    public void validateStudentCollegeMajor(String collegeName, String majorName) {
        validateCollegeMajorPair(collegeName, majorName, true);
    }

    public void validateTeacherCollegeMajor(String collegeName, String majorName) {
        validateCollegeMajorPair(collegeName, majorName, false);
    }

    private void validateCollegeMajorPair(String collegeName, String majorName, boolean required) {
        boolean hasCollege = StringUtils.hasText(collegeName);
        boolean hasMajor = StringUtils.hasText(majorName);

        if (!hasCollege && !hasMajor) {
            if (required) {
                throw new BusinessException("学院和专业不能为空");
            }
            return;
        }
        if (!hasCollege || !hasMajor) {
            throw new BusinessException("学院和专业必须同时填写");
        }

        SysCollege college = sysCollegeMapper.selectOne(new LambdaQueryWrapper<SysCollege>()
                .eq(SysCollege::getCollegeName, collegeName.trim())
                .eq(SysCollege::getEnabled, true)
                .last("limit 1"));
        if (college == null) {
            throw new BusinessException("学院不存在或已停用");
        }

        Long count = sysMajorMapper.selectCount(new LambdaQueryWrapper<SysMajor>()
                .eq(SysMajor::getCollegeId, college.getId())
                .eq(SysMajor::getMajorName, majorName.trim())
                .eq(SysMajor::getEnabled, true));
        if (count == 0) {
            throw new BusinessException("专业不存在或不属于所选学院");
        }
    }

    private void ensureCollegeNameUnique(String collegeName, Long excludeId) {
        LambdaQueryWrapper<SysCollege> wrapper = new LambdaQueryWrapper<SysCollege>()
                .eq(SysCollege::getCollegeName, collegeName);
        if (excludeId != null) {
            wrapper.ne(SysCollege::getId, excludeId);
        }
        if (sysCollegeMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("学院名称已存在");
        }
    }

    private void ensureMajorNameUnique(Long collegeId, String majorName, Long excludeId) {
        LambdaQueryWrapper<SysMajor> wrapper = new LambdaQueryWrapper<SysMajor>()
                .eq(SysMajor::getCollegeId, collegeId)
                .eq(SysMajor::getMajorName, majorName);
        if (excludeId != null) {
            wrapper.ne(SysMajor::getId, excludeId);
        }
        if (sysMajorMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("该学院下专业名称已存在");
        }
    }

    private void ensureGuidanceTeacherUnique(String teacherName, String college, Long excludeId) {
        LambdaQueryWrapper<SysGuidanceTeacher> wrapper = new LambdaQueryWrapper<SysGuidanceTeacher>()
                .eq(SysGuidanceTeacher::getTeacherName, teacherName)
                .eq(SysGuidanceTeacher::getCollege, college);
        if (excludeId != null) {
            wrapper.ne(SysGuidanceTeacher::getId, excludeId);
        }
        if (sysGuidanceTeacherMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("该指导教师已存在");
        }
    }

    private SysCollege getCollegeEntity(Long id) {
        SysCollege college = sysCollegeMapper.selectById(id);
        if (college == null) {
            throw new BusinessException("学院不存在");
        }
        return college;
    }

    private SysMajor getMajorEntity(Long id) {
        SysMajor major = sysMajorMapper.selectById(id);
        if (major == null) {
            throw new BusinessException("专业不存在");
        }
        return major;
    }

    private SysGuidanceTeacher getGuidanceTeacherEntity(Long id) {
        SysGuidanceTeacher teacher = sysGuidanceTeacherMapper.selectById(id);
        if (teacher == null) {
            throw new BusinessException("指导教师不存在");
        }
        return teacher;
    }

    private MajorVO toMajorVO(SysMajor major) {
        MajorVO vo = new MajorVO();
        BeanUtils.copyProperties(major, vo);
        return vo;
    }

    private GuidanceTeacherVO toGuidanceTeacherVO(SysGuidanceTeacher teacher) {
        GuidanceTeacherVO vo = new GuidanceTeacherVO();
        BeanUtils.copyProperties(teacher, vo);
        return vo;
    }
}
