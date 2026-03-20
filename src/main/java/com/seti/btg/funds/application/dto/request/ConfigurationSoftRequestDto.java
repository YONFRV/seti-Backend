package com.seti.btg.funds.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConfigurationSoftRequestDto {
    @NotBlank(message = "El nombre es obligatorio")
    @Schema(example = "Nombre de Variable")
    private String name;
    @Schema(example = "customerModel")
    @NotBlank(message = "El grupo es obligatorio")
    private String group;
    @NotBlank(message = "Variable")
    private String value;
    @NotNull(message = "Estado de la configuraciòn es obligatorio")
    @Schema(example = "true", allowableValues = {"true", "false"})
    private Boolean state;
}
