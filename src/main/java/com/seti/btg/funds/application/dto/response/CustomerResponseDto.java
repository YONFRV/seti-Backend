package com.seti.btg.funds.application.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;
@Data
@Builder
public class CustomerResponseDto {
    private UUID id;
    private String name;
    private Long balance;

    public CustomerResponseDto(UUID id, String name, Long availableBalance) {
        this.id = id;
        this.name = name;
        this.balance = availableBalance;
    }
}
