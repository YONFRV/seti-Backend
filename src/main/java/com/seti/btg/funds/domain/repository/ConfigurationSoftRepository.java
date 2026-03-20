package com.seti.btg.funds.domain.repository;

import com.seti.btg.funds.domain.model.ConfigurationSoftModel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConfigurationSoftRepository {
    ConfigurationSoftModel save(ConfigurationSoftModel configurationSoftModel);
    List<ConfigurationSoftModel> findAllByGroup(String group);
    Optional<ConfigurationSoftModel> findById(UUID id);
    ConfigurationSoftModel update(ConfigurationSoftModel configurationSoftModel); // ✅

}
