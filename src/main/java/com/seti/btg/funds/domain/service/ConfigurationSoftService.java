package com.seti.btg.funds.domain.service;

import com.seti.btg.funds.domain.exception.NotFoundException;
import com.seti.btg.funds.domain.model.ConfigurationSoftModel;
import com.seti.btg.funds.domain.repository.ConfigurationSoftRepository;

import java.util.List;
import java.util.UUID;


public class ConfigurationSoftService {

    private final ConfigurationSoftRepository configurationSoftRepository;

    public ConfigurationSoftService(ConfigurationSoftRepository configurationSoftRepository) {
        this.configurationSoftRepository = configurationSoftRepository;
    }

    public ConfigurationSoftModel createConfigurationSoft(ConfigurationSoftModel requestDto){
        try{
            return configurationSoftRepository.save(requestDto);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public ConfigurationSoftModel updateConfigurationSoft(ConfigurationSoftModel configurationSoft){
        try{
            return configurationSoftRepository.update(configurationSoft);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public ConfigurationSoftModel findById(UUID configurationSoftModelId) {
        return configurationSoftRepository.findById(configurationSoftModelId)
                .orElseThrow(() -> new NotFoundException(
                        "ConfigurationSoftModel no encontrado: id=" + configurationSoftModelId));
    }

    public List<ConfigurationSoftModel> findAllByGroup(String group) {
        try{
            return configurationSoftRepository.findAllByGroup(group);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


}
