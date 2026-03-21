package com.seti.btg.funds.domain.service;

import com.seti.btg.funds.domain.exception.AlreadyExistsException;
import com.seti.btg.funds.domain.exception.NotFoundException;
import com.seti.btg.funds.domain.exception.InvalidDataException;
import com.seti.btg.funds.domain.model.AuthUserModel;
import com.seti.btg.funds.domain.model.ConfigurationSoftModel;
import com.seti.btg.funds.domain.model.CustomerModel;
import com.seti.btg.funds.domain.port.in.AuthUseCase;
import com.seti.btg.funds.domain.repository.ConfigurationSoftRepository;
import com.seti.btg.funds.domain.repository.CustomerRepository;

import java.util.List;
import java.util.UUID;

public class CustomerDomainService {

    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
    private final AuthUseCase authUseCase;

    private final CustomerRepository customerRepository;
    private final ConfigurationSoftRepository configurationSoftRepository;

    public CustomerDomainService(AuthUseCase authUseCase,
                                 CustomerRepository customerRepository,
                                 ConfigurationSoftRepository configurationSoftRepository) {
        this.authUseCase = authUseCase;
        this.customerRepository = customerRepository;
        this.configurationSoftRepository = configurationSoftRepository;
    }

    public CustomerModel createCustomer(CustomerModel customerModel,String password) {
        validateEmailFormat(customerModel.getEmail());
        List<ConfigurationSoftModel> initialAmount = configurationSoftRepository.findAllByGroup("customerModel");
        if (!initialAmount.isEmpty()) {
            ConfigurationSoftModel first = initialAmount.get(0);
            customerModel.setAvailableBalance(Long.parseLong(first.getValue()));
        }
        if (customerRepository.existsByEmailIgnoreCase(customerModel.getEmail())) {
            throw new AlreadyExistsException(
                    "El correo ya está registrado");
        }
        if (customerRepository.existsByPhone(customerModel.getPhone())) {
            throw new AlreadyExistsException(
                    "El celular ya está registrado");
        }
        String resultCreateUser = authUseCase.register(
                new AuthUserModel(customerModel.getEmail(), password, "CUSTOMER")
        );
        customerModel.setId(UUID.fromString(resultCreateUser));
        return customerRepository.save(customerModel);
    }

    public CustomerModel findById(UUID customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException(
                        "CustomerModel no encontrado: id=" + customerId));
    }

    public CustomerModel findByEmail(String email) {
        validateEmailFormat(email);

        return customerRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException(
                        "CustomerModel no encontrado para el email proporcionado"));
    }

    private void validateEmailFormat(String email) {
        if (email == null || email.isBlank()) {
            throw new InvalidDataException("El email es requerido");
        }
        if (!email.matches(EMAIL_REGEX)) {
            throw new InvalidDataException(
                    "El email ingresado no tiene un formato válido");
        }
    }


    public CustomerModel debitBalance(CustomerModel customer, long fundMinAmount, String nameFund) {
        customer.debit(fundMinAmount, nameFund);           // regla de negocio en el modelo
        return customerRepository.save(customer);          // persiste el nuevo saldo
    }


    public CustomerModel creditBalance(CustomerModel customer, long amount) {
        customer.credit(amount);                           // regla de negocio en el modelo
        return customerRepository.save(customer);          // persiste el nuevo saldo
    }


}