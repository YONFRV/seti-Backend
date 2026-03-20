package com.seti.btg.funds.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class FundRequestDto {
    @NotBlank(message = "El nombre es obligatorio")
    private String name;
    @NotNull(message = "El monto mínimo es obligatorio")
    @Positive(message = "El monto mínimo debe ser mayor a cero")
    private Long minAmount;
    @NotBlank(message = "La categoria es obligatorio")
    private String category;
    @NotNull(message = "Estado de la Fund es obligatorio")
    @Schema(example = "true", allowableValues = {"true", "false"})
    private Boolean state;
}
