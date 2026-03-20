package com.seti.btg.funds.domain.model;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;
@Data
@Builder
public class ConfigurationSoftModel {
    private UUID id;
    private String name;
    private String group;
    private String value;
    private Boolean state;
}
