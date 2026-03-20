package com.seti.btg.funds.application.usecase;

import com.seti.btg.funds.application.dto.request.TransactionRequestDto;
import com.seti.btg.funds.application.dto.response.TransactionResponseDto;
import com.seti.btg.funds.domain.exception.InvalidDataException;
import com.seti.btg.funds.domain.model.CustomerModel;
import com.seti.btg.funds.domain.model.FundModel;
import com.seti.btg.funds.domain.model.TransactionModel;
import com.seti.btg.funds.domain.port.out.NotificationPort;
import com.seti.btg.funds.domain.service.CustomerDomainService;
import com.seti.btg.funds.domain.service.FundService;
import com.seti.btg.funds.domain.service.TransactionService;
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
@DisplayName("TransactionUseCase - Pruebas unitarias")
class TransactionUseCaseTest {

    @Mock private TransactionService transactionService;
    @Mock private CustomerDomainService customerService;
    @Mock private FundService fundService;
    @Mock private NotificationPort notificationPort;

    @InjectMocks
    private TransactionUseCase transactionUseCase;

    private UUID customerId;
    private UUID fundId;
    private UUID transactionId;
    private CustomerModel customer;
    private FundModel fund;

    @BeforeEach
    void setUp() {
        customerId    = UUID.randomUUID();
        fundId        = UUID.randomUUID();
        transactionId = UUID.randomUUID();

        customer = CustomerModel.builder()
                .id(customerId)
                .name("Ana Gómez")
                .email("ana.gomez@email.com")
                .phone("3109876543")
                .availableBalance(500_000L)
                .build();

        fund = FundModel.builder()
                .id(fundId)
                .name("FPV_BTG_PACTUAL_RECAUDADORA")
                .minAmount(75_000L)
                .category("FPV")
                .state(true)
                .build();
    }

    private TransactionRequestDto buildRequest(long amount, String notifPref) {
        return new TransactionRequestDto(
                customerId.toString(),
                fundId.toString(),
                amount,
                notifPref
        );
    }

    private TransactionModel buildTransaction(String type) {
        return TransactionModel.builder()
                .id(transactionId)
                .userId(customerId)
                .fundId(fundId)
                .nameFund(fund.getName())
                .amount(75_000L)
                .type(type)
                .notificationPreference("email")
                .date(System.currentTimeMillis())
                .build();
    }


    @Test
    @DisplayName("apertura - OK: primera suscripción crea transacción tipo APERTURA")
    void apertura_ok_firstSubscription_createsAperturaTransaction() {
        TransactionModel savedTxn = buildTransaction("APERTURA");

        when(customerService.findById(customerId)).thenReturn(customer);
        when(fundService.findById(fundId)).thenReturn(fund);
        when(transactionService.findByUserId(customerId)).thenReturn(Collections.emptyList());
        when(customerService.debitBalance(eq(customer), eq(75_000L), eq(fund.getName())))
                .thenReturn(customer);
        when(transactionService.createTransaction(any())).thenReturn(savedTxn);

        TransactionResponseDto result = transactionUseCase.apertura(buildRequest(75_000L, "email"));

        assertThat(result).isNotNull();
        assertThat(result.getType()).isEqualTo("APERTURA");
        verify(notificationPort).notifySubscription(
                eq("email"), eq(customer.getEmail()), eq(fund.getName()), eq(fund.getMinAmount()));
    }

    @Test
    @DisplayName("apertura - OK: suscripción existente crea transacción tipo RECAUDO")
    void apertura_ok_existingSubscription_createsRecaudoTransaction() {
        TransactionModel savedRecaudo = buildTransaction("RECAUDO");

        when(customerService.findById(customerId)).thenReturn(customer);
        when(fundService.findById(fundId)).thenReturn(fund);
        when(transactionService.findByUserId(customerId)).thenReturn(List.of(buildTransaction("APERTURA")));
        when(customerService.debitBalance(any(), anyLong(), anyString())).thenReturn(customer);
        when(transactionService.createTransaction(any())).thenReturn(savedRecaudo);

        TransactionResponseDto result = transactionUseCase.apertura(buildRequest(75_000L, "email"));

        assertThat(result.getType()).isEqualTo("RECAUDO");
    }

    @Test
    @DisplayName("apertura - ERROR: monto menor al mínimo del fondo lanza InvalidDataException")
    void apertura_amountBelowFundMinimum_throwsInvalidDataException() {
        when(customerService.findById(customerId)).thenReturn(customer);
        when(fundService.findById(fundId)).thenReturn(fund);

        assertThatThrownBy(() -> transactionUseCase.apertura(buildRequest(50_000L, "email")))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("monto minimo");

        verify(transactionService, never()).createTransaction(any());
        verifyNoInteractions(notificationPort);
    }

    @Test
    @DisplayName("apertura - ERROR: saldo insuficiente lanza InvalidDataException con mensaje BTG exacto")
    void apertura_insufficientBalance_throwsInvalidDataExceptionWithBtgMessage() {
        CustomerModel clienteSinSaldo = CustomerModel.builder()
                .id(customerId).name("Ana Gómez").email("ana.gomez@email.com")
                .phone("3109876543").availableBalance(10_000L).build();

        when(customerService.findById(customerId)).thenReturn(clienteSinSaldo);
        when(fundService.findById(fundId)).thenReturn(fund);

        assertThatThrownBy(() -> transactionUseCase.apertura(buildRequest(75_000L, "email")))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("No tiene saldo disponible para vincularse al fondo")
                .hasMessageContaining(fund.getName());

        verify(transactionService, never()).createTransaction(any());
        verifyNoInteractions(notificationPort);
    }

    @Test
    @DisplayName("apertura - OK: notificación enviada al teléfono cuando preferencia es SMS")
    void apertura_ok_sendsSmsNotificationWhenPreferenceSms() {
        TransactionModel savedTxn = TransactionModel.builder()
                .id(UUID.randomUUID()).userId(customerId).fundId(fundId)
                .nameFund(fund.getName()).amount(75_000L).type("APERTURA")
                .notificationPreference("sms").date(System.currentTimeMillis()).build();

        when(customerService.findById(customerId)).thenReturn(customer);
        when(fundService.findById(fundId)).thenReturn(fund);
        when(transactionService.findByUserId(customerId)).thenReturn(Collections.emptyList());
        when(customerService.debitBalance(any(), anyLong(), anyString())).thenReturn(customer);
        when(transactionService.createTransaction(any())).thenReturn(savedTxn);

        transactionUseCase.apertura(buildRequest(75_000L, "sms"));

        verify(notificationPort).notifySubscription(eq("sms"), eq(customer.getPhone()), anyString(), anyLong());
    }

    @Test
    @DisplayName("cancelacion - OK: cancela suscripción, retorna saldo y notifica")
    void cancelacion_ok_refundsBalanceAndNotifies() {
        TransactionModel originalTxn = buildTransaction("APERTURA");
        TransactionModel cancelTxn   = buildTransaction("CANCELACION");

        when(transactionService.findByTransactionCancele(transactionId)).thenReturn(Optional.empty());
        when(transactionService.findById(transactionId)).thenReturn(Optional.of(originalTxn));
        when(customerService.findById(originalTxn.getUserId())).thenReturn(customer);
        when(customerService.creditBalance(any(), anyLong())).thenReturn(customer);
        when(transactionService.createTransaction(any())).thenReturn(cancelTxn);

        TransactionResponseDto result = transactionUseCase.cancelacion(transactionId.toString());

        assertThat(result.getType()).isEqualTo("CANCELACION");
        verify(customerService).creditBalance(eq(customer), eq(originalTxn.getAmount()));
        verify(notificationPort).notifyCancellation(anyString(), anyString(), anyString(), anyLong());
    }

    @Test
    @DisplayName("cancelacion - ERROR: transacción ya cancelada lanza InvalidDataException")
    void cancelacion_alreadyCancelled_throwsInvalidDataException() {
        when(transactionService.findByTransactionCancele(transactionId))
                .thenReturn(Optional.of(buildTransaction("CANCELACION")));

        assertThatThrownBy(() -> transactionUseCase.cancelacion(transactionId.toString()))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("ya fue cancelada");

        verify(customerService, never()).creditBalance(any(), anyLong());
        verifyNoInteractions(notificationPort);
    }


    @Test
    @DisplayName("historialByUsuario - OK: retorna lista con transacciones del usuario")
    void historialByUsuario_ok_returnsTransactionList() {
        when(transactionService.findByUserId(customerId))
                .thenReturn(List.of(buildTransaction("APERTURA"), buildTransaction("CANCELACION")));

        List<TransactionResponseDto> result =
                transactionUseCase.historialByUsuario(customerId.toString());

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("historialByUsuario - OK: retorna lista vacía cuando no hay transacciones")
    void historialByUsuario_ok_returnsEmptyList() {
        when(transactionService.findByUserId(customerId)).thenReturn(Collections.emptyList());

        List<TransactionResponseDto> result =
                transactionUseCase.historialByUsuario(customerId.toString());

        assertThat(result).isEmpty();
    }
}