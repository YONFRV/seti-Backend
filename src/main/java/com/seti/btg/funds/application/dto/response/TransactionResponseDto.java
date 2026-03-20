package com.seti.btg.funds.application.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;
@Data
@Builder
public class TransactionResponseDto {
    private final UUID id;
    private final UUID userId;
    private final UUID fundId;
    private final UUID transactionCancele;
    private final String nameFund;
    private final Long amount;
    private final String type;
    private String notificationPreference;
    private final long date;
}
