package com.seti.btg.funds.application.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class FundResponseDto {
    private UUID id;
    private String name;
    private Long minAmount;
    private String category;
    private Boolean state;
}
