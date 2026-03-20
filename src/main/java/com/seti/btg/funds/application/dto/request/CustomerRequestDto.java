package com.seti.btg.funds.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CustomerRequestDto {
    @NotBlank(message = "El nombre es obligatorio")
    @Schema(example = "Yon Fredy Romero")
    private String name;
    @Schema(example = "yon@gmail.com")
    @Email(message = "Debe ser un correo válido")
    @NotBlank(message = "El email es obligatorio")
    private String email;
    @Schema(example = "3163378465")
    @NotBlank(message = "El telefono es obligatorio")
    @Pattern(regexp = "^[0-9+\\-() ]{10,}$", message = "Teléfono inválido")
    private String phone;
    @NotBlank(message = "Password no puede ser vació")
    String password;
}
