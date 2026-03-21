package com.seti.btg.funds.infrastructure.config;


import com.seti.btg.funds.domain.port.in.AuthUseCase;
import com.seti.btg.funds.domain.repository.ConfigurationSoftRepository;
import com.seti.btg.funds.domain.repository.CustomerRepository;
import com.seti.btg.funds.domain.repository.FundRepository;
import com.seti.btg.funds.domain.repository.TransactionRepository;
import com.seti.btg.funds.domain.service.ConfigurationSoftService;
import com.seti.btg.funds.domain.service.CustomerDomainService;
import com.seti.btg.funds.domain.service.FundService;
import com.seti.btg.funds.domain.service.TransactionService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfig {

    @Bean
    public CustomerDomainService customerDomainService(
            AuthUseCase authUseCase, CustomerRepository customerRepository,
            ConfigurationSoftRepository configurationSoftRepository
            ) {
        return new CustomerDomainService(authUseCase,customerRepository,configurationSoftRepository);
    }
    @Bean
    public ConfigurationSoftService configurationSoftService(
            ConfigurationSoftRepository configurationSoftRepository) {
        return new ConfigurationSoftService(configurationSoftRepository);
    }

    @Bean
    public FundService fundService(
            FundRepository fundRepository) {
        return new FundService(fundRepository);
    }

    @Bean
    public TransactionService transactionService(
            TransactionRepository transactionRepository) {
        return new TransactionService(transactionRepository);
    }

}