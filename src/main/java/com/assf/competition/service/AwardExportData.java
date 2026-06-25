package com.assf.competition.service;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class AwardExportData {
    
    @ExcelProperty("竞赛名称")
    private String competitionName;
    
    @ExcelProperty("年度")
    private Integer year;
    
    @ExcelProperty("作品名称")
    private String workName;
    
    @ExcelProperty("负责人学号")
    private String leaderStudentNo;
    
    @ExcelProperty("负责人姓名")
    private String leaderStudentName;
    
    @ExcelProperty("负责人学院")
    private String leaderStudentCollege;
    
    @ExcelProperty("获奖时间")
    private String awardTime;
    
    @ExcelProperty("获奖类别")
    private String awardCategory;
    
    @ExcelProperty("获奖等级")
    private String awardLevel;
    
    @ExcelProperty("奖金金额")
    private String awardAmount;
    
    @ExcelProperty("指导教师")
    private String guidanceTeacherName;
    
    @ExcelProperty("指导教师学院")
    private String guidanceTeacherCollege;
    
    @ExcelProperty("状态")
    private String statusDesc;
    
    @ExcelProperty("审核人")
    private String reviewerName;
    
    @ExcelProperty("审核时间")
    private String reviewedAt;
    
    @ExcelProperty("提交时间")
    private String submittedAt;
}
