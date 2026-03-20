package com.seti.btg.funds.domain.repository;

import com.seti.btg.funds.domain.model.TransactionModel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository {
    TransactionModel saveTransaccion(TransactionModel txn);
    List<TransactionModel> findHistorialByUsuario(UUID usuarioId);
    Optional<TransactionModel> findById(String transactionId); // ← nuevo
    Optional<TransactionModel> findByTransactionCancele(UUID transactionCancele); // ← nuevo

}
