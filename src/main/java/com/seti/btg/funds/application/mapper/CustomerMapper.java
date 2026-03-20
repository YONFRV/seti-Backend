package com.seti.btg.funds.application.mapper;


import com.seti.btg.funds.application.dto.request.CustomerRequestDto;
import com.seti.btg.funds.application.dto.response.CustomerResponseDto;
import com.seti.btg.funds.domain.model.CustomerModel;

public class CustomerMapper {
    
    public static CustomerModel toDomain(CustomerRequestDto request) {
        return CustomerModel.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .build();
    }

    public static CustomerResponseDto toResponse(CustomerModel customerModel) {
        return CustomerResponseDto.builder()
                .id(customerModel.getId())
                .name(customerModel.getName())
                .balance(customerModel.getAvailableBalance())
                .build();
    }
}