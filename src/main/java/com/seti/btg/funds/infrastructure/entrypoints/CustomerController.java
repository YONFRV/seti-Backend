package com.seti.btg.funds.infrastructure.entrypoints;


import com.seti.btg.funds.application.dto.request.CustomerRequestDto;
import com.seti.btg.funds.application.dto.response.CustomerResponseDto;
import com.seti.btg.funds.application.usecase.CustomerUseCase;
import com.seti.btg.funds.infrastructure.entrypoints.docs.customer.CustomerErrorExamples;
import com.seti.btg.funds.infrastructure.entrypoints.docs.customer.CustomerExamples;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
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

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@EnableMethodSecurity
@Tag(name = "Customers", description = "Gestión de clientes")
public class CustomerController {

    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    private final CustomerUseCase customerUseCase;

    @Operation(
            summary = "Crear un nuevo cliente",
            description = "Permite registrar un cliente en el sistema",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Cliente creado correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CustomerResponseDto.class),
                            examples = @ExampleObject(
                                    name = "Respuesta exitosa",
                                    value = CustomerExamples.CREATE_RESPONSE
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos o cliente ya registrado",
                    content = @Content(
                            mediaType = "application/json",
                            examples = {
                                    @ExampleObject(
                                            name = "Email duplicado",
                                            value = CustomerErrorExamples.EMAIL_ALREADY_EXISTS
                                    ),
                                    @ExampleObject(
                                            name = "Email inválido",
                                            value = CustomerErrorExamples.INVALID_EMAIL_FORMAT
                                    )
                            }
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<CustomerResponseDto> createCustomer(
            @Valid @RequestBody CustomerRequestDto request
    ) {
        log.info("event=create_customer status=started");

        CustomerResponseDto response = customerUseCase.createCustomer(request);

        log.info("event=create_customer status=success customerId={}", response.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // -------------------------------------------------------------------------
    // GET CUSTOMER BY ID
    // -------------------------------------------------------------------------

    @Operation(
            summary = "Obtener cliente por ID",
            description = "Retorna la información de un cliente dado su UUID",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Cliente encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CustomerResponseDto.class),
                            examples = @ExampleObject(
                                    name = "Respuesta exitosa",
                                    value = CustomerExamples.GET_BY_ID_RESPONSE
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cliente no encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "No encontrado",
                                    value = CustomerErrorExamples.CUSTOMER_NOT_FOUND
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "UUID inválido",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "UUID inválido",
                                    value = CustomerErrorExamples.INVALID_UUID
                            )
                    )
            )
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<CustomerResponseDto> getCustomerById(
            @Parameter(description = "UUID del cliente", required = true)
            @PathVariable String id
    ) {
        log.info("event=get_customer_by_id status=started customerId={}", id);

        CustomerResponseDto response = customerUseCase.getCustomerById(id);

        log.info("event=get_customer_by_id status=success customerId={}", id);

        return ResponseEntity.ok(response);
    }

    // -------------------------------------------------------------------------
    // GET CUSTOMER BY EMAIL
    // -------------------------------------------------------------------------

    @Operation(
            summary = "Obtener cliente por email",
            description = "Retorna la información de un cliente dado su email",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Cliente encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CustomerResponseDto.class),
                            examples = @ExampleObject(
                                    name = "Respuesta exitosa",
                                    value = CustomerExamples.GET_BY_EMAIL_RESPONSE
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cliente no encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "No encontrado",
                                    value = CustomerErrorExamples.CUSTOMER_NOT_FOUND
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Email inválido",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Email inválido",
                                    value = CustomerErrorExamples.INVALID_EMAIL_FORMAT
                            )
                    )
            )
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<CustomerResponseDto> getCustomerByEmail(
            @Parameter(description = "Email del cliente", required = true)
            @RequestParam String email
    ) {
        log.info("event=get_customer_by_email status=started");

        CustomerResponseDto response = customerUseCase.getCustomerByEmail(email);

        log.info("event=get_customer_by_email status=success");

        return ResponseEntity.ok(response);
    }
}