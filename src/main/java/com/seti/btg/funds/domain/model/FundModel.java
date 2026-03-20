package com.seti.btg.funds.domain.model;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class FundModel {
    private UUID id;
    private String name;
    private Long minAmount;
    private String category;
    private Boolean state;
}
