package com.seti.btg.funds.infrastructure.entrypoints;

import com.seti.btg.funds.application.dto.request.FundRequestDto;
import com.seti.btg.funds.application.dto.response.FundResponseDto;
import com.seti.btg.funds.application.usecase.FundUseCase;
import com.seti.btg.funds.infrastructure.entrypoints.docs.fund.FundExamples;
import com.seti.btg.funds.infrastructure.entrypoints.docs.fund.FundErrorExamples;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
@RestController
@RequestMapping("/api/v1/fund")
@RequiredArgsConstructor
@EnableMethodSecurity
@Tag(name = "Funds", description = "Gestión de fondos")
public class FundController {

    private static final Logger log = LoggerFactory.getLogger(FundController.class);

    private final FundUseCase fundUseCase;

    @Operation(
            summary = "Crear un fondo",
            description = "Permite crear un fondo de inversión",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Fondo creado correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = FundResponseDto.class),
                            examples = @ExampleObject(
                                    name = "Respuesta exitosa",
                                    value = FundExamples.CREATE_RESPONSE
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Error validación",
                                    value = FundErrorExamples.INVALID_REQUEST
                            )
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FundResponseDto> createFund(
            @Valid @RequestBody FundRequestDto request
    ) {
        log.info("event=create_fund status=started");

        FundResponseDto response = fundUseCase.createFund(request);

        log.info("event=create_fund status=success fundId={}", response.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Obtener fondo por ID",
            description = "Retorna un fondo dado su UUID",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Fondo encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = FundResponseDto.class),
                            examples = @ExampleObject(
                                    name = "Respuesta exitosa",
                                    value = FundExamples.GET_BY_ID_RESPONSE
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Fondo no encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = FundErrorExamples.FUND_NOT_FOUND
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "UUID inválido",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = FundErrorExamples.INVALID_UUID
                            )
                    )
            )
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FundResponseDto> getFundById(
            @Parameter(description = "UUID del fondo", required = true)
            @PathVariable String id
    ) {
        log.info("event=get_fund_by_id status=started fundId={}", id);

        FundResponseDto response = fundUseCase.getFundById(id);

        log.info("event=get_fund_by_id status=success fundId={}", id);

        return ResponseEntity.ok(response);
    }


    @Operation(
            summary = "Listar fondos",
            description = "Obtiene todos los fondos disponibles",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de fondos",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(
                                    schema = @Schema(implementation = FundResponseDto.class)
                            ),
                            examples = @ExampleObject(
                                    name = "Lista de fondos",
                                    value = FundExamples.GET_ALL_RESPONSE
                            )
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Error interno")
    })

    @GetMapping("/all-founts")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<List<FundResponseDto>> getAllFunds() {
        // 👇 agrega esto
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        List<FundResponseDto> response = fundUseCase.allFund();
        return ResponseEntity.ok(response);
    }
}