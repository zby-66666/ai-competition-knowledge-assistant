package com.assf.competition.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "年度竞赛发布DTO")
public class CompetitionYearDTO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "竞赛ID")
    private Long competitionId;

    @Schema(description = "年度")
    private Integer year;

    @Schema(description = "参赛形式：1个人/2团队")
    private Integer formType;

    @Schema(description = "是否开放申报")
    private Boolean isOpen;

    @Schema(description = "申报开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyStartAt;

    @Schema(description = "申报结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyEndAt;

    @Schema(description = "是否清空申报时间（仅更新时使用）")
    private Boolean clearApplyTime;

    @Schema(description = "审核教师用户ID")
    private Long reviewTeacherUserId;

    @Schema(description = "备注")
    private String remark;
}
