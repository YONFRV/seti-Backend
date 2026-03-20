package com.seti.btg.funds.domain.model;
import com.seti.btg.funds.infrastructure.exception.SaldoInsuficienteException;
import lombok.*;

import java.util.UUID;


@Data
@Builder
public class CustomerModel {
    private UUID id;
    private String name;
    private String email;
    private String phone;
    private long availableBalance;

    public void credit(long  amount) {
        this.availableBalance += amount;
    }

    public void debit(long  fundMinAmount, String nameFund) {
        if (this.availableBalance < fundMinAmount) {
            throw new SaldoInsuficienteException(
                    "No tiene saldo disponible para vincularse al fondo " + nameFund);
        }
        this.availableBalance -= fundMinAmount;
    }


}
