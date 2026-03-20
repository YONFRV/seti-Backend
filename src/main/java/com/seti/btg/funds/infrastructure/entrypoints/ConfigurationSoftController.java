package com.seti.btg.funds.infrastructure.entrypoints;

import com.seti.btg.funds.application.dto.request.ConfigurationSoftRequestDto;
import com.seti.btg.funds.application.dto.response.ConfigurationSoftResponseDto;
import com.seti.btg.funds.application.usecase.ConfigurationSoftUseCase;
import io.swagger.v3.oas.annotations.Parameter;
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
@RequestMapping("/api/v1/configuration-soft")
@RequiredArgsConstructor
@EnableMethodSecurity
@Tag(name = "Configuration", description = "Gestión de configuraciòn de variables")
public class ConfigurationSoftController {

    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);
    private final ConfigurationSoftUseCase configurationSoftUseCase;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ConfigurationSoftResponseDto> createConfigurationSoft(
            @Valid @RequestBody ConfigurationSoftRequestDto request
    ) {
        ConfigurationSoftResponseDto response = configurationSoftUseCase.createConfigurationSoft(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ConfigurationSoftResponseDto> getConfigurationSofById(
            @Parameter(description = "UUID del configurationSof", required = true)
            @PathVariable String id
    ) {
        ConfigurationSoftResponseDto response = configurationSoftUseCase.getConfigurationSoftById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ConfigurationSoftResponseDto> updateConfigurationSofById(
            @Parameter(description = "UUID del configurationSof", required = true)
            @PathVariable String id,
            @Valid @RequestBody ConfigurationSoftRequestDto request
    ) {
        ConfigurationSoftResponseDto response = configurationSoftUseCase.updateConfiguration(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all-configurations/{group}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ConfigurationSoftResponseDto>> allConfigurationSofById(
            @Parameter(description = "Group del configurationSof", required = true)
            @PathVariable String group
    ) {
        List<ConfigurationSoftResponseDto> response = configurationSoftUseCase.allConfigurationSofById(group);
        return ResponseEntity.ok(response);
    }

    
}
