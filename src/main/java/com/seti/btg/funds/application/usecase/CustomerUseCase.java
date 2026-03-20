package com.seti.btg.funds.application.usecase;

import com.seti.btg.funds.application.dto.request.CustomerRequestDto;
import com.seti.btg.funds.application.dto.response.CustomerResponseDto;
import com.seti.btg.funds.application.mapper.CustomerMapper;
import com.seti.btg.funds.domain.exception.AlreadyExistsException;
import com.seti.btg.funds.domain.exception.NotFoundException;
import com.seti.btg.funds.domain.model.AuthUserModel;
import com.seti.btg.funds.domain.model.CustomerModel;
import com.seti.btg.funds.domain.port.in.AuthUseCase;
import com.seti.btg.funds.domain.service.CustomerDomainService;
import com.seti.btg.funds.infrastructure.exception.PersistenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CustomerUseCase {

    private static final Logger log = LoggerFactory.getLogger(CustomerUseCase.class);

    private final CustomerDomainService customerDomainService;
    private final AuthUseCase authUseCase;

    public CustomerUseCase(CustomerDomainService customerDomainService, AuthUseCase authUseCase) {
        this.customerDomainService = customerDomainService;
        this.authUseCase = authUseCase;
    }

    public CustomerResponseDto createCustomer(CustomerRequestDto request) {
        CustomerModel customerModel = CustomerMapper.toDomain(request);
        customerModel.setEmail(normalizeEmail(customerModel.getEmail()));
        customerModel.setPhone(normalizePhone(customerModel.getPhone()));
        String resultCreateUser = authUseCase.register(
                new AuthUserModel(request.getEmail(), request.getPassword(), "CUSTOMER")
        );
        customerModel.setId(UUID.fromString(resultCreateUser));
        try {
            CustomerModel saved = customerDomainService.createCustomer(customerModel);
            log.info("event=customerModel.created customerId={}", saved.getId());
            return CustomerMapper.toResponse(saved);

        } catch (AlreadyExistsException e) {
            log.warn("event=customerModel.create.rejected reason=alreadyExists message={}",
                    e.getMessage());
            throw e;

        } catch (PersistenceException e) {
            log.error("event=customerModel.create.failed reason=persistenceError");
            throw e;
        }
    }


    public CustomerResponseDto getCustomerById(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Se requiere el UUID del customer para la búsqueda");
        }

        UUID id = parseUUID(customerId);

        try {
            CustomerModel customerModel = customerDomainService.findById(id);

            log.info("event=customerModel.found customerId={}", id);

            return CustomerMapper.toResponse(customerModel);

        } catch (NotFoundException e) {
            log.warn("event=customer.notFound customerId={}", id);
            throw e;

        } catch (PersistenceException e) {
            log.error("event=customer.findById.failed customerId={} reason=persistenceError", id);
            throw e;
        }
    }

    public CustomerResponseDto getCustomerByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Se requiere el email del customer para la búsqueda");
        }

        String normalized = normalizeEmail(email);

        try {
            CustomerModel customerModel = customerDomainService.findByEmail(normalized);
            System.out.println(customerModel);
            log.info("event=customerModel.foundByEmail customerId={}", customerModel.getId());

            return CustomerMapper.toResponse(customerModel);

        } catch (NotFoundException e) {
            log.warn("event=customer.notFoundByEmail");
            throw e;

        } catch (PersistenceException e) {
            log.error("event=customer.findByEmail.failed reason=persistenceError");
            throw e;
        }
    }

    private static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private static String normalizePhone(String phone) {
        return phone == null ? null : phone.trim().replaceAll("\\s+", "");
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