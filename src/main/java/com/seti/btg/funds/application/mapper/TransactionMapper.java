package com.seti.btg.funds.application.mapper;

import com.seti.btg.funds.application.dto.request.TransactionRequestDto;
import com.seti.btg.funds.application.dto.response.TransactionResponseDto;
import com.seti.btg.funds.domain.model.FundModel;
import com.seti.btg.funds.domain.model.TransactionModel;

import java.util.UUID;

public class TransactionMapper {

    public static TransactionModel toDomain(FundModel fundModel,
                                            TransactionRequestDto transactionRequestDto) {
        return TransactionModel.builder()
                .userId(UUID.fromString(transactionRequestDto.getUserId()))
                .fundId(UUID.fromString(transactionRequestDto.getFundId()))
                .nameFund(fundModel.getName())
                .amount(fundModel.getMinAmount())
                .notificationPreference(transactionRequestDto.getNotificationPreference())
                .build();
    }

    public static TransactionResponseDto toResponse(TransactionModel transactionModel) {
        return TransactionResponseDto.builder()
                .id(transactionModel.getId())
                .userId(transactionModel.getUserId())
                .fundId(transactionModel.getFundId())
                .transactionCancele(transactionModel.getTransactionCancele())
                .nameFund(transactionModel.getNameFund())
                .amount(transactionModel.getAmount())
                .type(transactionModel.getType())
                .notificationPreference(transactionModel.getNotificationPreference())
                .date(transactionModel.getDate())
                .build();
    }
}
