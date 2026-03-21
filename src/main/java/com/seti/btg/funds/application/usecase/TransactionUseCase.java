package com.seti.btg.funds.application.usecase;

import com.seti.btg.funds.application.dto.request.TransactionRequestDto;
import com.seti.btg.funds.application.dto.response.TransactionResponseDto;
import com.seti.btg.funds.application.mapper.TransactionMapper;
import com.seti.btg.funds.domain.exception.AlreadyExistsException;
import com.seti.btg.funds.domain.exception.InvalidDataException;
import com.seti.btg.funds.domain.model.CustomerModel;
import com.seti.btg.funds.domain.model.FundModel;
import com.seti.btg.funds.domain.model.TransactionModel;
import com.seti.btg.funds.domain.port.out.NotificationPort;
import com.seti.btg.funds.domain.service.CustomerDomainService;
import com.seti.btg.funds.domain.service.FundService;
import com.seti.btg.funds.domain.service.TransactionService;
import com.seti.btg.funds.infrastructure.exception.PersistenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TransactionUseCase {

    private static final Logger log = LoggerFactory.getLogger(TransactionUseCase.class); // ← era FundUseCase

    private final TransactionService transactionService;
    private final CustomerDomainService customerService;
    private final FundService fundService;
    private final NotificationPort notificationPort;
    public TransactionUseCase(
            TransactionService transactionService,
            CustomerDomainService customerService,
            FundService fundService, NotificationPort notificationPort) {
        this.transactionService = transactionService;
        this.customerService   = customerService;
        this.fundService       = fundService;
        this.notificationPort = notificationPort;
    }

    // -------------------------------------------------------------------------
    // APERTURA: vincular cliente a un fondo
    // -------------------------------------------------------------------------

    public TransactionResponseDto apertura(TransactionRequestDto dto) {
        try {
        // 1. Obtener cliente y fondo — lanzan ResourceNotFoundException si no existen
        CustomerModel customer = customerService.findById(UUID.fromString(dto.getUserId()));
        FundModel     fund     = fundService.findById(UUID.fromString(dto.getFundId()));
        //subscriptionValidation(customer.getId(),fund.getId());
        // 2. Regla: saldo suficiente para cubrir el monto mínimo del fondo
            if(fund.getMinAmount() > dto.getAmount()){
                String msg = "El monto registrado no supera el monto minimo de $"+fund.getMinAmount() +" fondo " + fund.getName();
                throw new InvalidDataException(msg);
            }
            // 2. Regla: saldo suficiente para cubrir el monto mínimo del balance
            if ((customer.getAvailableBalance() < dto.getAmount() ) &&
                    (customer.getAvailableBalance() == 0)) {
            String msg = "No tiene saldo disponible para vincularse al fondo " + fund.getName();
            log.warn("event=transaction.apertura.rejected reason=insufficientBalance " +
                            "customerId={} fundId={} balance={} minAmount={}",
                    dto.getUserId(), dto.getFundId(),
                    customer.getAvailableBalance(), fund.getMinAmount());
            throw new InvalidDataException(msg);
        }
            boolean resultActive = hasActiveSubscription(customer.getId(), fund.getId());
            TransactionModel txn;
            if(resultActive){
                txn = TransactionModel.createRecaudo(
                        UUID.fromString(dto.getUserId()),
                        fund,
                        dto
                );
            }else{
                txn = TransactionModel.createApertura(
                        UUID.fromString(dto.getUserId()),
                        fund,
                        dto
                );
            }

            // 4. Descontar saldo del cliente
            customerService.debitBalance(customer, dto.getAmount(), fund.getName());

            // 5. Persistir transacción
            TransactionModel TransactionSave = transactionService.createTransaction(txn);
            log.info("event=transaction.apertura.ok transactionId={} customerId={} fundId={} amount={}",
                    TransactionSave.getId(), dto.getUserId(), dto.getFundId(), fund.getMinAmount());
            String dataSent;
            if ("Email".equalsIgnoreCase(txn.getNotificationPreference())) {
                dataSent=customer.getEmail();
            }else{
                dataSent=customer.getPhone();
            }
            notificationPort.notifySubscription(
                    TransactionSave.getNotificationPreference(),
                    dataSent,
                    fund.getName(),
                    fund.getMinAmount()
            );
            return TransactionMapper.toResponse(TransactionSave);

        } catch (AlreadyExistsException e) {
            log.warn("event=transaction.apertura.rejected reason=alreadyExists message={}", e.getMessage());
            throw e;
        } catch (PersistenceException e) {
            log.error("event=transaction.apertura.failed reason=persistenceError customerId={} fundId={}",
                    dto.getUserId(), dto.getFundId());
            throw e;
        }
    }



    // -------------------------------------------------------------------------
    // CANCELACIÓN: desvincular cliente de un fondo y retornar el saldo
    // -------------------------------------------------------------------------

    public TransactionResponseDto cancelacion(String transactionId) {
        Optional<TransactionModel>  resultConsult = transactionService.findByTransactionCancele(UUID.fromString(transactionId));
        if(resultConsult.isPresent()){
            String msg = "Esta transacciòn ya fue cancelada del fondo"+resultConsult.get().getNameFund();
            throw new InvalidDataException(msg);
        }
        Optional<TransactionModel> original = transactionService.findById(UUID.fromString(transactionId));
        if(original.isPresent()){
            TransactionModel transaccional = original.get();
            CustomerModel customer = customerService.findById(transaccional.getUserId());
            try {
                TransactionModel txnCancelacion = TransactionModel.createCancelacion(transaccional);
                customerService.creditBalance(customer, original.get().getAmount());
                TransactionModel saved = transactionService.createTransaction(txnCancelacion);
                log.info("event=transaction.cancelacion.ok transactionId={} originalId={} customerId={} amount={}",
                        saved.getId(), transactionId, transaccional.getUserId(), transaccional.getAmount());
                String dataSent;
                if ("Email".equalsIgnoreCase(original.get().getNotificationPreference())) {
                    dataSent=customer.getEmail();
                }else{
                    dataSent=customer.getPhone();
                }
                notificationPort.notifyCancellation(
                        txnCancelacion.getNotificationPreference(),
                        dataSent,
                        txnCancelacion.getNameFund(),
                        txnCancelacion.getAmount()
                );
                return TransactionMapper.toResponse(saved);
            } catch (PersistenceException e) {
                log.error("event=transaction.cancelacion.failed reason=persistenceError transactionId={}", transactionId);
                throw e;
            }
        }else{
            String msg = "El fondo a cancelar no existe";
            throw new InvalidDataException(msg);
        }

    }

    // -------------------------------------------------------------------------
    // HISTORIAL: consultar transacciones de un usuario
    // -------------------------------------------------------------------------

    public java.util.List<TransactionResponseDto> historialByUsuario(String userId) {
        return transactionService.findByUserId(UUID.fromString(userId))
                .stream()
                .map(TransactionMapper::toResponse)
                .toList();
    }

    private void subscriptionValidation(UUID userId, UUID fundId) {
        List<TransactionModel> transactions = transactionService
                .findByUserId(userId);

        boolean yaActivo = transactions.stream()
                .filter(t -> t.getFundId().equals(fundId))
                .anyMatch(t -> "APERTURA".equals(t.getType()));

        if (yaActivo) {
            throw new AlreadyExistsException(
                    "Ya tienes una suscripción activa en el fondo");
        }
    }
    private boolean hasActiveSubscription(UUID userId, UUID fundId) {
        List<TransactionModel> transactions = transactionService.findByUserId(userId);
        return transactions.stream()
                .filter(t -> t.getFundId().equals(fundId))
                .anyMatch(t -> "APERTURA".equals(t.getType()));
    }
}