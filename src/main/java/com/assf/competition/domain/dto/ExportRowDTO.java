package com.assf.competition.domain.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * Excel导出行模型（严格按模板列顺序）
 */
@Data
public class ExportRowDTO {
    
    @ExcelProperty(value = "序号", index = 0)
    @ColumnWidth(8)
    private Integer rowNum;
    
    @ExcelProperty(value = "学院", index = 1)
    @ColumnWidth(20)
    private String college;
    
    @ExcelProperty(value = "专业", index = 2)
    @ColumnWidth(25)
    private String major;
    
    @ExcelProperty(value = "十位学号", index = 3)
    @ColumnWidth(15)
    private String studentNo;
    
    @ExcelProperty(value = "学生姓名", index = 4)
    @ColumnWidth(12)
    private String studentName;
    
    @ExcelProperty(value = "身份证号", index = 5)
    @ColumnWidth(22)
    private String idCardNo;
    
    @ExcelProperty(value = "工商卡号（无工商卡再填农行卡号）", index = 6)
    @ColumnWidth(30)
    private String bankCardNo;
    
    @ExcelProperty(value = "竞赛名称", index = 7)
    @ColumnWidth(30)
    private String competitionName;
    
    @ExcelProperty(value = "竞赛形式", index = 8)
    @ColumnWidth(10)
    private String competitionForm;
    
    @ExcelProperty(value = "参赛作品名称", index = 9)
    @ColumnWidth(25)
    private String workName;
    
    @ExcelProperty(value = "指导教师姓名", index = 10)
    @ColumnWidth(15)
    private String guidanceTeacherName;
    
    @ExcelProperty(value = "指导教师所在学院", index = 11)
    @ColumnWidth(20)
    private String guidanceTeacherCollege;
    
    @ExcelProperty(value = "获奖时间", index = 12)
    @ColumnWidth(12)
    private String awardTime;
    
    @ExcelProperty(value = "获奖类别", index = 13)
    @ColumnWidth(10)
    private String awardCategory;
    
    @ExcelProperty(value = "获奖等级", index = 14)
    @ColumnWidth(10)
    private String awardLevel;
    
    @ExcelProperty(value = "获奖金额", index = 15)
    @ColumnWidth(10)
    private String awardAmount;
    
    @ExcelProperty(value = "获奖证书！", index = 16)
    @ColumnWidth(30)
    private String certificateFile;
}
