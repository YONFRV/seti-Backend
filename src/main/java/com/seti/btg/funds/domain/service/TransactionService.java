package com.seti.btg.funds.domain.service;
import com.seti.btg.funds.domain.model.TransactionModel;
import com.seti.btg.funds.domain.repository.TransactionRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class TransactionService {

    private final TransactionRepository transactionRepository;


    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public TransactionModel createTransaction(TransactionModel requestDto){
        try{
            return transactionRepository.saveTransaccion(requestDto);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<TransactionModel> findByUserId(UUID userId) {
        try{
            return transactionRepository.findHistorialByUsuario(userId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public Optional<TransactionModel>  findByTransactionCancele(UUID userId) {
        try{
            return transactionRepository.findByTransactionCancele(userId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<TransactionModel> findById (UUID id){
        try{
            return transactionRepository.findById(String.valueOf(id));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }




}
