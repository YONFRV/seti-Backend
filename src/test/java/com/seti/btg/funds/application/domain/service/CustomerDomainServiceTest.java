package com.seti.btg.funds.application.domain.service;

import com.seti.btg.funds.domain.exception.AlreadyExistsException;
import com.seti.btg.funds.domain.exception.InvalidDataException;
import com.seti.btg.funds.domain.exception.NotFoundException;
import com.seti.btg.funds.domain.model.ConfigurationSoftModel;
import com.seti.btg.funds.domain.model.CustomerModel;
import com.seti.btg.funds.domain.repository.ConfigurationSoftRepository;
import com.seti.btg.funds.domain.repository.CustomerRepository;
import com.seti.btg.funds.domain.service.CustomerDomainService;
import com.seti.btg.funds.infrastructure.exception.SaldoInsuficienteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerDomainService - Pruebas unitarias")
class CustomerDomainServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ConfigurationSoftRepository configurationSoftRepository;

    @InjectMocks
    private CustomerDomainService customerDomainService;

    private CustomerModel customerModel;
    private UUID customerId;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        customerModel = CustomerModel.builder()
                .id(customerId)
                .name("Juan Pérez")
                .email("juan.perez@email.com")
                .phone("3001234567")
                .availableBalance(500_000L)
                .build();
    }


    @Test
    @DisplayName("createCustomer - OK: crea cliente con saldo inicial de configuración")
    void createCustomer_ok_withInitialBalanceFromConfig() {
        ConfigurationSoftModel config = ConfigurationSoftModel.builder()
                .value("500000")
                .build();
        when(configurationSoftRepository.findAllByGroup("customerModel"))
                .thenReturn(List.of(config));
        when(customerRepository.existsByEmailIgnoreCase(customerModel.getEmail()))
                .thenReturn(false);
        when(customerRepository.existsByPhone(customerModel.getPhone()))
                .thenReturn(false);
        when(customerRepository.save(any(CustomerModel.class)))
                .thenReturn(customerModel);

        CustomerModel result = customerDomainService.createCustomer(customerModel,null);

        assertThat(result).isNotNull();
        assertThat(result.getAvailableBalance()).isEqualTo(500_000L);
        verify(customerRepository).save(customerModel);
    }

    @Test
    @DisplayName("createCustomer - ERROR: email con formato inválido lanza InvalidDataException")
    void createCustomer_invalidEmail_throwsInvalidDataException() {
        customerModel = CustomerModel.builder()
                .email("email-invalido")
                .phone("3001234567")
                .build();

        assertThatThrownBy(() -> customerDomainService.createCustomer(customerModel,null))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("formato válido");

        verifyNoInteractions(customerRepository);
    }

    @Test
    @DisplayName("createCustomer - ERROR: email nulo lanza InvalidDataException")
    void createCustomer_nullEmail_throwsInvalidDataException() {
        customerModel = CustomerModel.builder()
                .email(null)
                .phone("3001234567")
                .build();

        assertThatThrownBy(() -> customerDomainService.createCustomer(customerModel,null))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("requerido");
    }

    @Test
    @DisplayName("createCustomer - ERROR: email duplicado lanza AlreadyExistsException")
    void createCustomer_duplicateEmail_throwsAlreadyExistsException() {
        when(configurationSoftRepository.findAllByGroup("customerModel"))
                .thenReturn(Collections.emptyList());
        when(customerRepository.existsByEmailIgnoreCase(customerModel.getEmail()))
                .thenReturn(true);

        assertThatThrownBy(() -> customerDomainService.createCustomer(customerModel,null))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessageContaining("correo ya está registrado");

        verify(customerRepository, never()).save(any());
    }

    @Test
    @DisplayName("createCustomer - ERROR: teléfono duplicado lanza AlreadyExistsException")
    void createCustomer_duplicatePhone_throwsAlreadyExistsException() {
        when(configurationSoftRepository.findAllByGroup("customerModel"))
                .thenReturn(Collections.emptyList());
        when(customerRepository.existsByEmailIgnoreCase(customerModel.getEmail()))
                .thenReturn(false);
        when(customerRepository.existsByPhone(customerModel.getPhone()))
                .thenReturn(true);

        assertThatThrownBy(() -> customerDomainService.createCustomer(customerModel,null))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessageContaining("celular ya está registrado");

        verify(customerRepository, never()).save(any());
    }

    @Test
    @DisplayName("findById - OK: retorna cliente existente")
    void findById_ok_returnsCustomer() {
        when(customerRepository.findById(customerId))
                .thenReturn(Optional.of(customerModel));

        CustomerModel result = customerDomainService.findById(customerId);

        assertThat(result).isEqualTo(customerModel);
    }

    @Test
    @DisplayName("findById - ERROR: cliente no encontrado lanza NotFoundException")
    void findById_notFound_throwsNotFoundException() {
        when(customerRepository.findById(customerId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerDomainService.findById(customerId))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("CustomerModel no encontrado");
    }

    @Test
    @DisplayName("findByEmail - OK: retorna cliente por email")
    void findByEmail_ok_returnsCustomer() {
        when(customerRepository.findByEmailIgnoreCase(customerModel.getEmail()))
                .thenReturn(Optional.of(customerModel));

        CustomerModel result = customerDomainService.findByEmail(customerModel.getEmail());

        assertThat(result.getEmail()).isEqualTo(customerModel.getEmail());
    }

    @Test
    @DisplayName("findByEmail - ERROR: email no encontrado lanza NotFoundException")
    void findByEmail_notFound_throwsNotFoundException() {
        when(customerRepository.findByEmailIgnoreCase(anyString()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerDomainService.findByEmail("noexiste@email.com"))
                .isInstanceOf(NotFoundException.class);
    }


    @Test
    @DisplayName("debitBalance - OK: descuenta monto del saldo disponible")
    void debitBalance_ok_discountsBalance() {
        long montoFondo = 75_000L;
        when(customerRepository.save(any(CustomerModel.class))).thenReturn(customerModel);

        customerDomainService.debitBalance(customerModel, montoFondo, "FPV_BTG_PACTUAL_RECAUDADORA");

        assertThat(customerModel.getAvailableBalance()).isEqualTo(425_000L); // 500000 - 75000
        verify(customerRepository).save(customerModel);
    }

    @Test
    @DisplayName("debitBalance - ERROR: saldo insuficiente lanza SaldoInsuficienteException")
    void debitBalance_insufficientBalance_throwsSaldoInsuficienteException() {
        long montoFondoMayorAlSaldo = 600_000L;

        assertThatThrownBy(() ->
                customerDomainService.debitBalance(customerModel, montoFondoMayorAlSaldo, "FDO-ACCIONES"))
                .isInstanceOf(SaldoInsuficienteException.class)
                .hasMessageContaining("No tiene saldo disponible para vincularse al fondo FDO-ACCIONES");

        verify(customerRepository, never()).save(any());
    }


    @Test
    @DisplayName("creditBalance - OK: retorna monto al saldo del cliente al cancelar suscripción")
    void creditBalance_ok_addsAmountToBalance() {
        long montoRetorno = 125_000L;
        when(customerRepository.save(any(CustomerModel.class))).thenReturn(customerModel);

        customerDomainService.creditBalance(customerModel, montoRetorno);

        assertThat(customerModel.getAvailableBalance()).isEqualTo(625_000L); // 500000 + 125000
        verify(customerRepository).save(customerModel);
    }
}