package com.seti.btg.funds.domain.model;

import com.seti.btg.funds.application.dto.request.TransactionRequestDto;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class TransactionModel {
    private final UUID id;
    private final UUID userId;
    private final UUID fundId;
    private final UUID transactionCancele;
    private final String nameFund;
    private final Long amount;
    private final String type;
    private String notificationPreference;
    private final long date;

    public static TransactionModel createApertura(UUID userId, FundModel fundModel,
                                                  TransactionRequestDto dto) {
        return new TransactionModel(
                UUID.randomUUID(),
                userId,
                fundModel.getId(),
                null,
                fundModel.getName(),
                dto.getAmount(),
                "APERTURA",
                dto.getNotificationPreference(),
                System.currentTimeMillis()
        );
    }

    public static TransactionModel createRecaudo(UUID userId, FundModel fundModel,
                                                  TransactionRequestDto dto) {
        return new TransactionModel(
                UUID.randomUUID(),
                userId,
                fundModel.getId(),
                null,
                fundModel.getName(),
                dto.getAmount(),
                "RECAUDO",
                dto.getNotificationPreference(),
                System.currentTimeMillis()
        );
    }

    public static TransactionModel createCancelacion(TransactionModel transactionModel) {
        return new TransactionModel(
                UUID.randomUUID(),
                transactionModel.userId,
                transactionModel.fundId,
                transactionModel.id,
                transactionModel.getNameFund(),
                transactionModel.getAmount(),
                "CANCELACION",
                transactionModel.getNotificationPreference(),
                System.currentTimeMillis()
        );
    }

}
