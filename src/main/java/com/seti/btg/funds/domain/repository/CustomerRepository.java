package com.seti.btg.funds.domain.repository;


import com.seti.btg.funds.domain.model.CustomerModel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository {
    CustomerModel save(CustomerModel customerModel);
    Optional<CustomerModel> findById(UUID id);
    List<CustomerModel> findAll();
    void deleteById(UUID id);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByPhone(String phone);
    Optional<CustomerModel>  findByEmailIgnoreCase(String email);
}
