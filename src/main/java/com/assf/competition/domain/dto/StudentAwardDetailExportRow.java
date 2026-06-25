package com.assf.competition.domain.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class StudentAwardDetailExportRow {

    @ExcelProperty("学号")
    private String studentNo;

    @ExcelProperty("姓名")
    private String studentName;

    @ExcelProperty("学院")
    private String college;

    @ExcelProperty("专业")
    private String major;

    @ExcelProperty("竞赛名称")
    private String competitionName;

    @ExcelProperty("年度")
    private Integer year;

    @ExcelProperty("作品名称")
    private String workName;

    @ExcelProperty("获奖时间")
    private String awardTime;

    @ExcelProperty("获奖类别")
    private String awardCategory;

    @ExcelProperty("获奖等级")
    private String awardLevel;

    @ExcelProperty("奖金金额")
    private String awardAmount;

    @ExcelProperty("状态")
    private String statusDesc;
}

