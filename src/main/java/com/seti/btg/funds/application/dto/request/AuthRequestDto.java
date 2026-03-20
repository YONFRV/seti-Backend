package com.seti.btg.funds.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
@Data
public class AuthRequestDto {
        @NotBlank(message = "Email no puede ser vació")
        @Schema(example = "correo@dominio.com")
        String email;
        @NotBlank(message = "Password no puede ser vació")
        String password;
        @NotBlank(message = "Role no puede ser vació")
        @Schema(example = "CUSTOMER", allowableValues = {"ADMIN", "CUSTOMER"})
        private String role;
}
