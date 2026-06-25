package com.assf.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "获奖汇总VO")
public class AwardSummaryVO {
    
    @ExcelIgnore
    @Schema(description = "申报ID")
    private Long id;
    
    @ExcelProperty(value = "竞赛名称", index = 0)
    @ColumnWidth(30)
    @Schema(description = "竞赛名称")
    private String competitionName;
    
    @ExcelProperty(value = "年度", index = 1)
    @ColumnWidth(10)
    @Schema(description = "年度")
    private Integer year;
    
    @ExcelProperty(value = "作品名称", index = 2)
    @ColumnWidth(25)
    @Schema(description = "作品名称")
    private String workName;
    
    @ExcelProperty(value = "学号", index = 3)
    @ColumnWidth(15)
    @Schema(description = "负责人学号")
    private String leaderStudentNo;
    
    @ExcelProperty(value = "学生姓名", index = 4)
    @ColumnWidth(12)
    @Schema(description = "负责人姓名")
    private String leaderStudentName;
    
    @ExcelProperty(value = "学院", index = 5)
    @ColumnWidth(20)
    @Schema(description = "负责人学院")
    private String leaderStudentCollege;
    
    @ExcelProperty(value = "获奖时间", index = 6)
    @ColumnWidth(12)
    @Schema(description = "获奖时间")
    private LocalDate awardTime;
    
    @ExcelProperty(value = "获奖类别", index = 7)
    @ColumnWidth(10)
    @Schema(description = "获奖类别")
    private String awardCategory;
    
    @ExcelProperty(value = "获奖等级", index = 8)
    @ColumnWidth(10)
    @Schema(description = "获奖等级")
    private String awardLevel;
    
    @ExcelProperty(value = "奖金金额", index = 9)
    @ColumnWidth(10)
    @Schema(description = "奖金金额")
    private BigDecimal awardAmount;
    
    @ExcelProperty(value = "指导教师", index = 10)
    @ColumnWidth(15)
    @Schema(description = "指导教师姓名")
    private String guidanceTeacherName;
    
    @ExcelProperty(value = "指导教师学院", index = 11)
    @ColumnWidth(20)
    @Schema(description = "指导教师学院")
    private String guidanceTeacherCollege;
    
    @ExcelIgnore
    @Schema(description = "状态")
    private Integer status;
    
    @ExcelProperty(value = "状态", index = 12)
    @ColumnWidth(10)
    @Schema(description = "状态描述")
    private String statusDesc;
    
    @ExcelProperty(value = "审核人", index = 13)
    @ColumnWidth(12)
    @Schema(description = "审核人姓名")
    private String reviewerName;
    
    @ExcelProperty(value = "审核时间", index = 14)
    @ColumnWidth(18)
    @Schema(description = "审核时间")
    private LocalDateTime reviewedAt;
    
    @ExcelProperty(value = "提交时间", index = 15)
    @ColumnWidth(18)
    @Schema(description = "提交时间")
    private LocalDateTime submittedAt;
}
