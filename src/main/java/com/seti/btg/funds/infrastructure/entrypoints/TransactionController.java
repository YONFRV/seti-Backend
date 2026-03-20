package com.seti.btg.funds.infrastructure.entrypoints;

import com.seti.btg.funds.application.dto.request.TransactionRequestDto;
import com.seti.btg.funds.application.dto.response.TransactionResponseDto;
import com.seti.btg.funds.application.usecase.TransactionUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transaccion")
@RequiredArgsConstructor
@EnableMethodSecurity
@Tag(name = "Transaccion", description = "Transacciones")
public class TransactionController {
    private static final Logger log = LoggerFactory.getLogger(FundController.class);

    private final TransactionUseCase transactionUseCase;

    @Operation(summary = "Vincular cliente a un fondo")
    @PostMapping("/apertura")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<TransactionResponseDto> apertura(
            @Valid  @RequestBody TransactionRequestDto dto) {

        log.info("event=transaction.apertura.request userId={} fundId={}",
                dto.getUserId(), dto.getFundId());

        TransactionResponseDto response = transactionUseCase.apertura(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @Operation(summary = "Cancelar suscripción a un fondo")
    @DeleteMapping("/cancelacion/{transactionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<TransactionResponseDto> cancelacion(
            @PathVariable String transactionId) {

        log.info("event=transaction.cancelacion.request transactionId={}", transactionId);

        TransactionResponseDto response = transactionUseCase.cancelacion(transactionId);
        return ResponseEntity.ok(response);
    }


    @Operation(summary = "Consultar historial de transacciones de un usuario")
    @GetMapping("/historial/{usuarioId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<List<TransactionResponseDto>> historial(
            @PathVariable String usuarioId) {

        log.info("event=transaction.historial.request usuarioId={}", usuarioId);

        List<TransactionResponseDto> response = transactionUseCase.historialByUsuario(usuarioId);
        return ResponseEntity.ok(response);
    }
}
