package com.assf.competition.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DictItemDTO {
    @NotBlank(message = "类型编码不能为空")
    private String typeCode;
    @NotBlank(message = "项编码不能为空")
    private String itemCode;
    @NotBlank(message = "项名称不能为空")
    private String itemName;
    private Integer sort = 0;
    private Boolean enabled = true;
}
