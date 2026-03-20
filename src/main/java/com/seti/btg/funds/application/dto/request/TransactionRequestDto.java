package com.seti.btg.funds.application.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class TransactionRequestDto {
    @NotBlank(message = "UUID de Cliente")
    private final String userId;
    @NotBlank(message = "UUID de Fondo")
    private final String fundId;
    @Min(value = 1, message = "El monto debe ser mayor a 0")
    @NotNull(message = "Monto minimo requerido")
    private final Long amount;
    @NotNull(message = "Enviar notificacion por email o sms")
    private final String notificationPreference;
}
