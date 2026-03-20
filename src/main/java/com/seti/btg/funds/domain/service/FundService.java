package com.seti.btg.funds.domain.service;

import com.seti.btg.funds.domain.exception.NotFoundException;
import com.seti.btg.funds.domain.model.FundModel;
import com.seti.btg.funds.domain.repository.FundRepository;

import java.util.List;
import java.util.UUID;

public class FundService {
    private final FundRepository fundRepository;

    public FundService(FundRepository fundRepository) {
        this.fundRepository = fundRepository;
    }


    public FundModel createFund(FundModel requestDto){
        try{
            return fundRepository.save(requestDto);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public FundModel updateConfigurationSoft(FundModel requestDto){
        try{
            return fundRepository.update(requestDto);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public FundModel findById(UUID fundId) {
        return fundRepository.findFundById(fundId)
                .orElseThrow(() -> new NotFoundException(
                        "Fund no encontrado: id=" + fundId));
    }

    public List<FundModel> fallFund() {
        try{
            return fundRepository.finAll();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
