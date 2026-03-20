package com.seti.btg.funds.application.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class ConfigurationSoftResponseDto {
    private UUID id;
    private String name;
    private String group;
    private String value;
    private Boolean state;

    public ConfigurationSoftResponseDto(UUID id, String name,String group,
                                        String value,Boolean state) {
        this.id = id;
        this.name = name;
        this.group = group;
        this.value = value;
        this.state = state;
    }
}
