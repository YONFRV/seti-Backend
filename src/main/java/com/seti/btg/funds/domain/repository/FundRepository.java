package com.seti.btg.funds.domain.repository;

import com.seti.btg.funds.domain.model.FundModel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface FundRepository {
    Optional<FundModel> findFundById(UUID fundId);
    FundModel save(FundModel fundModel);
    FundModel update(FundModel fundModel);
    List<FundModel> finAll();
}
