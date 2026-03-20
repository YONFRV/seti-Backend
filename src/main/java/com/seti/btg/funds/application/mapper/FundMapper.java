package com.seti.btg.funds.application.mapper;

import com.seti.btg.funds.application.dto.request.FundRequestDto;
import com.seti.btg.funds.application.dto.response.FundResponseDto;
import com.seti.btg.funds.domain.model.FundModel;

import java.util.List;
import java.util.stream.Collectors;

public class FundMapper {
    public static FundModel toDomain(FundRequestDto request) {
        return FundModel.builder()
                .name(request.getName())
                .minAmount(request.getMinAmount())
                .category(request.getCategory())
                .state(request.getState())
                .build();
    }

    public static FundResponseDto toResponse(FundModel fundModel) {
        return FundResponseDto.builder()
                .id(fundModel.getId())
                .name(fundModel.getName())
                .minAmount(fundModel.getMinAmount())
                .category(fundModel.getCategory())
                .state(fundModel.getState())
                .build();
    }

    public static List<FundResponseDto> toResponseList(List<FundModel> list) {
        return list.stream()
                .map(FundMapper::toResponse)
                .collect(Collectors.toList());
    }
}
