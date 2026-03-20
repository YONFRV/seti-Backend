package com.seti.btg.funds.application.domain.model;

import com.seti.btg.funds.domain.model.CustomerModel;
import com.seti.btg.funds.infrastructure.exception.SaldoInsuficienteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("CustomerModel - Reglas de negocio (debit / credit)")
class CustomerModelTest {

    private CustomerModel customer;

    @BeforeEach
    void setUp() {
        customer = CustomerModel.builder()
                .id(UUID.randomUUID())
                .name("Carlos López")
                .email("carlos@email.com")
                .phone("3201112233")
                .availableBalance(500_000L)   // saldo inicial BTG
                .build();
    }

    @Test
    @DisplayName("debit - OK: descuenta monto mínimo del fondo FPV_BTG_PACTUAL_RECAUDADORA (75.000)")
    void debit_ok_recaudadora() {
        customer.debit(75_000L, "FPV_BTG_PACTUAL_RECAUDADORA");
        assertThat(customer.getAvailableBalance()).isEqualTo(425_000L);
    }

    @Test
    @DisplayName("debit - OK: descuenta monto mínimo del fondo FPV_BTG_PACTUAL_ECOPETROL (125.000)")
    void debit_ok_ecopetrol() {
        customer.debit(125_000L, "FPV_BTG_PACTUAL_ECOPETROL");
        assertThat(customer.getAvailableBalance()).isEqualTo(375_000L);
    }

    @Test
    @DisplayName("debit - OK: descuenta monto mínimo del fondo FDO-ACCIONES (250.000)")
    void debit_ok_acciones() {
        customer.debit(250_000L, "FDO-ACCIONES");
        assertThat(customer.getAvailableBalance()).isEqualTo(250_000L);
    }

    @Test
    @DisplayName("debit - OK: saldo exactamente igual al monto mínimo no lanza excepción")
    void debit_ok_balanceExactlyEqualsMinAmount() {
        customer = CustomerModel.builder()
                .availableBalance(75_000L)
                .build();

        assertThatCode(() -> customer.debit(75_000L, "FPV_BTG_PACTUAL_RECAUDADORA"))
                .doesNotThrowAnyException();

        assertThat(customer.getAvailableBalance()).isEqualTo(0L);
    }

    @Test
    @DisplayName("debit - ERROR: saldo insuficiente lanza SaldoInsuficienteException con mensaje BTG")
    void debit_insufficientBalance_throwsSaldoInsuficienteException() {
        customer = CustomerModel.builder()
                .availableBalance(50_000L)
                .build();

        assertThatThrownBy(() -> customer.debit(75_000L, "FPV_BTG_PACTUAL_RECAUDADORA"))
                .isInstanceOf(SaldoInsuficienteException.class)
                .hasMessage("No tiene saldo disponible para vincularse al fondo FPV_BTG_PACTUAL_RECAUDADORA");
    }

    @Test
    @DisplayName("debit - ERROR: saldo en cero lanza SaldoInsuficienteException")
    void debit_zeroBalance_throwsSaldoInsuficienteException() {
        customer = CustomerModel.builder()
                .availableBalance(0L)
                .build();

        assertThatThrownBy(() -> customer.debit(50_000L, "DEUDAPRIVADA"))
                .isInstanceOf(SaldoInsuficienteException.class);
    }

    @Test
    @DisplayName("credit - OK: suma el monto al saldo disponible al cancelar suscripción")
    void credit_ok_addsAmountToBalance() {
        customer.credit(125_000L);
        assertThat(customer.getAvailableBalance()).isEqualTo(625_000L);
    }

    @Test
    @DisplayName("credit - OK: múltiples créditos acumulan correctamente")
    void credit_ok_multipleCreditsAccumulate() {
        customer.credit(75_000L);
        customer.credit(125_000L);
        assertThat(customer.getAvailableBalance()).isEqualTo(700_000L);
    }

    @Test
    @DisplayName("credit - OK: crédito de cero no modifica el saldo")
    void credit_ok_zeroAmountDoesNotChangeBalance() {
        customer.credit(0L);
        assertThat(customer.getAvailableBalance()).isEqualTo(500_000L);
    }
}
