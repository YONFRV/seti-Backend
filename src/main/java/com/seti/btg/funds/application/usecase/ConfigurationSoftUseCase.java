package com.seti.btg.funds.application.usecase;

import com.seti.btg.funds.application.dto.request.ConfigurationSoftRequestDto;
import com.seti.btg.funds.application.dto.response.ConfigurationSoftResponseDto;
import com.seti.btg.funds.application.mapper.ConfigurationSoftMapper;
import com.seti.btg.funds.domain.exception.AlreadyExistsException;
import com.seti.btg.funds.domain.exception.NotFoundException;
import com.seti.btg.funds.domain.model.ConfigurationSoftModel;
import com.seti.btg.funds.domain.service.ConfigurationSoftService;
import com.seti.btg.funds.infrastructure.exception.PersistenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;


@Service
public class ConfigurationSoftUseCase {
    private static final Logger log = LoggerFactory.getLogger(ConfigurationSoftUseCase.class);

    private final ConfigurationSoftService configurationSoftService;

    public ConfigurationSoftUseCase(ConfigurationSoftService configurationSoftService) {
        this.configurationSoftService = configurationSoftService;
    }

    public ConfigurationSoftResponseDto createConfigurationSoft(ConfigurationSoftRequestDto request) {
        ConfigurationSoftModel configurationSoftModel = ConfigurationSoftMapper.toDomain(request);

        try {
            ConfigurationSoftModel saved = configurationSoftService.createConfigurationSoft(configurationSoftModel);
            log.info("event=ConfigurationSoftModel.created customerId={}", saved.getId());
            return ConfigurationSoftMapper.toResponse(saved);

        } catch (AlreadyExistsException e) {
            log.warn("event=ConfigurationSoftModel.create.rejected reason=alreadyExists message={}",
                    e.getMessage());
            throw e;

        } catch (PersistenceException e) {
            log.error("event=ConfigurationSoftModel.create.failed reason=persistenceError");
            throw e;
        }
    }

    public ConfigurationSoftResponseDto getConfigurationSoftById(String configurationSoftId) {
        if (configurationSoftId == null || configurationSoftId.isBlank()) {
            throw new IllegalArgumentException(
                    "Se requiere el UUID del configurationSof para la búsqueda");
        }

        UUID id = parseUUID(configurationSoftId);

        try {
            ConfigurationSoftModel configurationSoftModel = configurationSoftService.findById(id);

            log.info("event=ConfigurationSoftModel.found customerId={}", id);

            return ConfigurationSoftMapper.toResponse(configurationSoftModel);

        } catch (NotFoundException e) {
            log.warn("event=ConfigurationSoftModel.notFound customerId={}", id);
            throw e;

        } catch (PersistenceException e) {
            log.error("event=ConfigurationSoftModel.findById.failed customerId={} reason=persistenceError", id);
            throw e;
        }
    }

    public ConfigurationSoftResponseDto updateConfiguration(String configurationSoftId, ConfigurationSoftRequestDto incoming) {
        if (configurationSoftId == null || configurationSoftId.isBlank()) {
            throw new IllegalArgumentException(
                    "Se requiere el UUID del configurationSoft para la búsqueda y actualización");
        }

        UUID id = parseUUID(configurationSoftId);

        ConfigurationSoftModel existing = configurationSoftService.findById(id); // lanza excepción si no existe

        if (!existing.getGroup().equals("customerModel")) {
            existing.setGroup(incoming.getGroup());
            existing.setName(incoming.getName());
            existing.setValue(incoming.getValue());
            existing.setState(incoming.getState());
        } else {
            existing.setValue(incoming.getValue());
        }
        ConfigurationSoftModel resultUpdate = configurationSoftService.updateConfigurationSoft(existing);
        return ConfigurationSoftMapper.toResponse(resultUpdate);
    }

    public List<ConfigurationSoftResponseDto> allConfigurationSofById(String group) {
        List<ConfigurationSoftModel> resultConsult = configurationSoftService.findAllByGroup(group); // lanza excepción si no existe
        return ConfigurationSoftMapper.toResponseList(resultConsult);
    }

    private static UUID parseUUID(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "El formato del UUID proporcionado no es válido: " + value);
        }
    }
}
