package com.example.market.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class AuditDTO {

    @NotNull(message = "审核结果不能为空")
    private Boolean approved;
}
