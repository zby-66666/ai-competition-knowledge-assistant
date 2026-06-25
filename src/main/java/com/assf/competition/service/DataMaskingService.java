package com.assf.competition.service;

import com.assf.competition.domain.vo.StudentProfileVO;
import org.springframework.stereotype.Service;

@Service
public class DataMaskingService {

    /**
     * 对学生档案进行脱敏处理
     * 注：身份证号和银行卡号已从系统中移除，此方法保留用于将来扩展
     */
    public StudentProfileVO maskStudentProfile(StudentProfileVO vo) {
        // 目前无需脱敏处理，直接返回
        return vo;
    }
}
