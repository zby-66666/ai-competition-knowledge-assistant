package com.assf.competition.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DictTypeDTO {
    @NotBlank(message = "类型编码不能为空")
    private String typeCode;
    @NotBlank(message = "类型名称不能为空")
    private String typeName;
    private Boolean enabled = true;
}
