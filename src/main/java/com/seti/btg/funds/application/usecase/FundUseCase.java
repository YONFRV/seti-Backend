package com.seti.btg.funds.application.usecase;

import com.seti.btg.funds.application.dto.request.FundRequestDto;
import com.seti.btg.funds.application.dto.response.FundResponseDto;
import com.seti.btg.funds.application.mapper.FundMapper;
import com.seti.btg.funds.domain.exception.AlreadyExistsException;
import com.seti.btg.funds.domain.exception.NotFoundException;
import com.seti.btg.funds.domain.model.FundModel;
import com.seti.btg.funds.domain.service.FundService;
import com.seti.btg.funds.infrastructure.exception.PersistenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class FundUseCase {

    private static final Logger log = LoggerFactory.getLogger(FundUseCase.class);

    private final FundService fundService;

    public FundUseCase(FundService fundService) {
        this.fundService = fundService;
    }

    public FundResponseDto createFund(FundRequestDto fundRequestDto){
        FundModel fundRequest = FundMapper.toDomain(fundRequestDto);

        try {
            FundModel saved = fundService.createFund(fundRequest);
            log.info("event=FundModel.created customerId={}", saved.getId());
            return FundMapper.toResponse(saved);

        } catch (AlreadyExistsException e) {
            log.warn("event=FundModel.create.rejected reason=alreadyExists message={}",
                    e.getMessage());
            throw e;

        } catch (PersistenceException e) {
            log.error("event=FundModel.create.failed reason=persistenceError");
            throw e;
        }
    }

    public FundResponseDto getFundById(String fundById) {
        if (fundById == null || fundById.isBlank()) {
            throw new IllegalArgumentException(
                    "Se requiere el UUID del Fund para la búsqueda");
        }
        UUID id = parseUUID(fundById);
        try {
            FundModel  FundModelResponse = fundService.findById(id);
            return FundMapper.toResponse(FundModelResponse);
        } catch (NotFoundException e) {
            log.warn("event=Fund.notFound FundId={}", id);
            throw e;

        } catch (PersistenceException e) {
            log.error("event=Fund.findById.failed FundId={} reason=persistenceError", id);
            throw e;
        }
    }

    public List<FundResponseDto> allFund() {
        try {
            List<FundModel> fundModelResponse = fundService.fallFund();
            return FundMapper.toResponseList(fundModelResponse);
        } catch (NotFoundException e) {
            log.warn("event=Fund.notFound Fondos");
            throw e;

        } catch (PersistenceException e) {
            log.error("event=Fund.all.failed FundId={} reason=persistenceError", "");
            throw e;
        }
    }

    private static UUID parseUUID(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "El formato del UUID proporcionado no es válido: " + value);
        }
    }

}

