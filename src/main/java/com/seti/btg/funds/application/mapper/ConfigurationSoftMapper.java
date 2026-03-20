package com.seti.btg.funds.application.mapper;

import com.seti.btg.funds.application.dto.request.ConfigurationSoftRequestDto;
import com.seti.btg.funds.application.dto.response.ConfigurationSoftResponseDto;

import com.seti.btg.funds.domain.model.ConfigurationSoftModel;

import java.util.List;
import java.util.stream.Collectors;

public class ConfigurationSoftMapper {
    public static ConfigurationSoftModel toDomain(ConfigurationSoftRequestDto request) {
        return ConfigurationSoftModel.builder()
                .name(request.getName())
                .group(request.getGroup())
                .value(request.getValue())
                .state(request.getState())
                .build();
    }

    public static ConfigurationSoftResponseDto toResponse(ConfigurationSoftModel configurationSoft) {
        return ConfigurationSoftResponseDto.builder()
                .id(configurationSoft.getId())
                .name(configurationSoft.getName())
                .group(configurationSoft.getGroup())
                .value(configurationSoft.getValue())
                .state(configurationSoft.getState())
                .build();
    }

    public static List<ConfigurationSoftResponseDto> toResponseList(List<ConfigurationSoftModel> list) {
        return list.stream()
                .map(ConfigurationSoftMapper::toResponse)
                .collect(Collectors.toList());
    }
}
