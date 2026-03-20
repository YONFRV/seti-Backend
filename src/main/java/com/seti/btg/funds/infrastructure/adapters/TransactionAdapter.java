package com.seti.btg.funds.infrastructure.adapters;

import com.seti.btg.funds.domain.model.TransactionModel;
import com.seti.btg.funds.domain.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.*;

@Repository
public class TransactionAdapter implements TransactionRepository {

    private static final Logger log = LoggerFactory.getLogger(TransactionAdapter.class); // ← era FundRepositoryAdapter

    private static final String FIELD_PK                   = "PK";
    private static final String FIELD_SK                   = "SK";
    private static final String PK_PREFIX                  = "TXN#";
    private static final String SK_VALUE                   = "METADATA";

    private static final String FIELD_ID                   = "id";
    private static final String FIELD_USER_ID              = "userId";
    private static final String FIELD_FUND_ID              = "fundId";
    private static final String FIELD_TRANSACTION_CANCELE  = "transactionCancele";
    private static final String FIELD_NAME_FUND            = "nameFund";
    private static final String FIELD_AMOUNT               = "amount";
    private static final String FIELD_TYPE                 = "type";
    private static final String FIELD_NOTIFICATION_PREF    = "notificationPreference";
    private static final String FIELD_DATE                 = "date";

    private final DynamoDbClient dynamoDbClient;
    private final String tableName;

    public TransactionAdapter(
            DynamoDbClient dynamoDbClient,
            @Value("${aws.dynamodb.table-transactions}") String tableName) {
        this.dynamoDbClient = dynamoDbClient;
        this.tableName = tableName;
    }


    @Override
    public TransactionModel saveTransaccion(TransactionModel txn) {
        String id = txn.getId().toString();
        long start = System.currentTimeMillis();

        try {
            dynamoDbClient.putItem(PutItemRequest.builder()
                    .tableName(tableName)
                    .item(toAttributeMap(txn))
                    .build());

            log.debug("event=dynamo.put.ok transactionId={} table={} durationMs={}",
                    id, tableName, elapsed(start));
            return txn;

        } catch (DynamoDbException e) {
            log.error("event=dynamo.put.failed transactionId={} table={} durationMs={}",
                    id, tableName, elapsed(start), e);
            throw new RuntimeException("No fue posible guardar la transacción id=" + id, e);
        }
    }

    @Override
    public Optional<TransactionModel> findById(String transactionId) {
        long start = System.currentTimeMillis();

        try {
            GetItemRequest request = GetItemRequest.builder()
                    .tableName(tableName)
                    .key(Map.of(
                            FIELD_PK, stringAttr(PK_PREFIX + transactionId),
                            FIELD_SK, stringAttr(SK_VALUE)
                    ))
                    .build();

            GetItemResponse response = dynamoDbClient.getItem(request);

            log.debug("event=dynamo.get.ok transactionId={} found={} table={} durationMs={}",
                    transactionId, response.hasItem(), tableName, elapsed(start));

            if (!response.hasItem()) {
                return Optional.empty();
            }

            return Optional.of(fromAttributeMap(response.item()));

        } catch (DynamoDbException e) {
            log.error("event=dynamo.get.failed transactionId={} table={} durationMs={}",
                    transactionId, tableName, elapsed(start), e);
            throw new RuntimeException("No fue posible obtener la transacción id=" + transactionId, e);
        }
    }

    @Override
    public Optional<TransactionModel> findByTransactionCancele(UUID transactionCancele) {
        long start = System.currentTimeMillis();

        try {
            ScanRequest request = ScanRequest.builder()
                    .tableName(tableName)
                    .filterExpression(FIELD_TRANSACTION_CANCELE + " = :transactionCancele")
                    .expressionAttributeValues(Map.of(
                            ":transactionCancele", stringAttr(transactionCancele.toString())
                    ))
                    .build();

            ScanResponse response = dynamoDbClient.scan(request);

            log.debug("event=dynamo.scan.ok transactionId={} found={} table={} durationMs={}",
                    transactionCancele, !response.items().isEmpty(), tableName, elapsed(start));

            return response.items().stream()
                    .findFirst()
                    .map(TransactionAdapter::fromAttributeMap);

        } catch (DynamoDbException e) {
            log.error("event=dynamo.scan.failed transactionId={} table={} durationMs={}",
                    transactionCancele, tableName, elapsed(start), e);
            throw new RuntimeException("No fue posible obtener la transacción id=" + transactionCancele, e);
        }
    }

    @Override
    public List<TransactionModel> findHistorialByUsuario(UUID usuarioId) {
        long start = System.currentTimeMillis();

        try {
            QueryRequest request = QueryRequest.builder()
                    .tableName(tableName)
                    .indexName("userId-index")
                    .keyConditionExpression("#uid = :uid")
                    .expressionAttributeNames(Map.of("#uid", FIELD_USER_ID))
                    .expressionAttributeValues(Map.of(":uid", stringAttr(String.valueOf(usuarioId))))
                    .scanIndexForward(false) // más reciente primero
                    .build();

            QueryResponse response = dynamoDbClient.query(request);

            log.debug("event=dynamo.query.ok userId={} count={} table={} durationMs={}",
                    usuarioId, response.count(), tableName, elapsed(start));

            return response.items().stream()
                    .map(TransactionAdapter::fromAttributeMap)
                    .toList();

        } catch (DynamoDbException e) {
            log.error("event=dynamo.query.failed userId={} table={} durationMs={}",
                    usuarioId, tableName, elapsed(start), e);
            throw new RuntimeException("No fue posible obtener el historial del usuario id=" + usuarioId, e);
        }
    }


    private static Map<String, AttributeValue> toAttributeMap(TransactionModel txn) {
        Map<String, AttributeValue> item = new HashMap<>();

        // Claves primarias
        item.put(FIELD_PK, stringAttr(PK_PREFIX + txn.getId()));
        item.put(FIELD_SK, stringAttr(SK_VALUE));

        item.put(FIELD_ID,            stringAttr(txn.getId().toString()));
        item.put(FIELD_USER_ID,       stringAttr(txn.getUserId().toString()));
        item.put(FIELD_FUND_ID,       stringAttr(txn.getFundId().toString()));
        item.put(FIELD_NAME_FUND,     stringAttr(txn.getNameFund()));
        item.put(FIELD_AMOUNT,        numberAttr(txn.getAmount()));
        item.put(FIELD_TYPE,          stringAttr(txn.getType()));
        item.put(FIELD_NOTIFICATION_PREF, stringAttr(txn.getNotificationPreference()));
        item.put(FIELD_DATE,          numberAttr(txn.getDate()));

        if (txn.getTransactionCancele() != null) {
            item.put(FIELD_TRANSACTION_CANCELE, stringAttr(txn.getTransactionCancele().toString()));
        }

        return item;
    }


    private static TransactionModel fromAttributeMap(Map<String, AttributeValue> item) {
        String rawCancele = optionalString(item, FIELD_TRANSACTION_CANCELE);

        return TransactionModel.builder()
                .id(UUID.fromString(requireString(item, FIELD_ID)))
                .userId(UUID.fromString(requireString(item, FIELD_USER_ID)))
                .fundId(UUID.fromString(requireString(item, FIELD_FUND_ID)))
                .transactionCancele(rawCancele != null ? UUID.fromString(rawCancele) : null)
                .nameFund(requireString(item, FIELD_NAME_FUND))
                .amount(requireNumber(item, FIELD_AMOUNT))
                .type(requireString(item, FIELD_TYPE))
                .notificationPreference(requireString(item, FIELD_NOTIFICATION_PREF))
                .date(requireNumber(item, FIELD_DATE))
                .build();
    }


    private static AttributeValue stringAttr(String value) {
        return AttributeValue.builder().s(value).build();
    }

    private static AttributeValue numberAttr(long value) {
        return AttributeValue.builder().n(String.valueOf(value)).build();
    }

    private static String requireString(Map<String, AttributeValue> item, String field) {
        AttributeValue attr = item.get(field);
        if (attr == null || attr.s() == null) {
            throw new IllegalStateException("Campo requerido ausente en DynamoDB: " + field);
        }
        return attr.s();
    }

    private static long requireNumber(Map<String, AttributeValue> item, String field) {
        AttributeValue attr = item.get(field);
        if (attr == null || attr.n() == null) {
            throw new IllegalStateException("Campo numérico requerido ausente en DynamoDB: " + field);
        }
        return Long.parseLong(attr.n());
    }

    private static String optionalString(Map<String, AttributeValue> item, String field) {
        AttributeValue attr = item.get(field);
        return (attr != null) ? attr.s() : null;
    }

    private static long elapsed(long startMs) {
        return System.currentTimeMillis() - startMs;
    }
}