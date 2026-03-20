package com.seti.btg.funds.application.usecase;

import com.seti.btg.funds.domain.model.CustomerModel;
import com.seti.btg.funds.domain.repository.CustomerRepository;
import com.seti.btg.funds.infrastructure.exception.PersistenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreateCustomerUseCase {

    private static final Logger log = LoggerFactory.getLogger(CreateCustomerUseCase.class);

    private final CustomerRepository customerRepository;

    public CreateCustomerUseCase(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public CustomerModel execute(CustomerModel customerModel) {

        if (customerRepository.existsByEmailIgnoreCase(customerModel.getEmail())) {
            log.warn("event=customerModel.create.rejected reason=duplicateEmail");
            throw new IllegalArgumentException("Ya existe un customerModel con ese email");
        }

        try {
            CustomerModel saved = customerRepository.save(customerModel);


            log.info("event=customerModel.created customerId={}", saved.getId());

            return saved;

        } catch (PersistenceException e) {

            log.error("event=customerModel.create.failed customerId={} reason=persistenceError",
                    customerModel.getId(), e);
            throw e;
        }
    }
}