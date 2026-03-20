package com.seti.btg.funds.infrastructure.adapters;

import com.seti.btg.funds.domain.model.FundModel;
import com.seti.btg.funds.domain.repository.FundRepository;
import com.seti.btg.funds.infrastructure.exception.PersistenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.*;
import java.util.stream.Collectors;


@Repository
public class FundRepositoryAdapter implements FundRepository {

    private static final Logger log = LoggerFactory.getLogger(FundRepositoryAdapter.class);
    private static final String FIELD_ID                = "id";
    private static final String FIELD_NAME              = "name";
    private static final String FIELD_MINAMOUNT             = "minAmount";
    private static final String FIELD_CATEGORY             = "category";
    private static final String FIELD_STATE             = "state";
    private static final String FIELD_PK    = "PK";
    private static final String FIELD_SK    = "SK";
    private static final String PK_PREFIX   = "FUND#";
    private static final String SK_VALUE    = "METADATA";


    private final DynamoDbClient dynamoDbClient;
    private final String tableName;

    public FundRepositoryAdapter(DynamoDbClient dynamoDbClient,@Value("${aws.dynamodb.table-funds}") String tableName) {
        this.dynamoDbClient = dynamoDbClient;
        this.tableName = tableName;
    }

    @Override
    public Optional<FundModel> findFundById(UUID fundId) {
        long start = System.currentTimeMillis();
        try {
            Map<String, AttributeValue> item = dynamoDbClient.getItem(GetItemRequest.builder()
                    .tableName(tableName)
                    .key(Map.of(
                            FIELD_PK, stringAttr(PK_PREFIX + fundId),
                            FIELD_SK, stringAttr(SK_VALUE)
                    ))
                    .build()).item();

            boolean found = item != null && !item.isEmpty();
            log.debug("event=dynamo.getItem.ok fundId={} found={} table={} durationMs={}",
                    fundId, found, tableName, elapsed(start));

            return found ? Optional.of(toModel(item)) : Optional.empty();

        } catch (DynamoDbException e) {
            log.error("event=dynamo.getItem.failed fundId={} table={} durationMs={}",
                    fundId, tableName, elapsed(start), e);
            throw new PersistenceException(
                    "No fue posible consultar el fondoId=" + fundId, e);
        }
    }

    @Override
    public FundModel save(FundModel model) {
        if (model.getId() == null) {
            model.setId(UUID.randomUUID());
        }
        String id = model.getId().toString();
        long start = System.currentTimeMillis();

        try {
            dynamoDbClient.putItem(PutItemRequest.builder()
                    .tableName(tableName)
                    .item(toAttributeMap(model))
                    .build());

            log.debug("event=dynamo.put.ok fundId={} table={} durationMs={}",
                    id, tableName, elapsed(start));
            return model;
        } catch (DynamoDbException e) {
            log.error("event=dynamo.put.failed fundId={} table={} durationMs={}",
                    id, tableName, elapsed(start), e);
            throw new RuntimeException("No fue posible guardar el Fondo id=" + id, e);
        }
    }


    @Override
    public FundModel update(FundModel fundModel) {
        UUID id = fundModel.getId(); // ✅ aquí se obtiene el ID del modelo
        long start = System.currentTimeMillis();

        try {
            dynamoDbClient.updateItem(UpdateItemRequest.builder()
                    .tableName(tableName)
                    .key(Map.of(
                            FIELD_PK, stringAttr(PK_PREFIX + id),
                            FIELD_SK, stringAttr(SK_VALUE)
                    ))
                    .updateExpression("""
                SET #name = :name,
                    #mam  = :minAmount,
                    #cat  = :category,
                    #st = :state
                """)
                    .expressionAttributeNames(Map.of(
                            "#name", FIELD_NAME,
                            "#mam",  FIELD_MINAMOUNT,
                            "#cat",  FIELD_CATEGORY,
                            "#st",   FIELD_STATE
                    ))
                    .expressionAttributeValues(Map.of(
                            ":name",  stringAttr(fundModel.getName()),
                            ":minAmount", stringAttr(String.valueOf(fundModel.getMinAmount())),
                            ":category", stringAttr(fundModel.getCategory()),
                            ":state", boolAttr(fundModel.getState())
                    ))
                    .conditionExpression("attribute_exists(PK)")
                    .build());

            log.debug("event=dynamo.update.ok configId={} table={} durationMs={}",
                    id, tableName, elapsed(start));

            return fundModel;

        } catch (ConditionalCheckFailedException e) {
            log.warn("event=dynamo.update.notFound configId={} table={} durationMs={}",
                    id, tableName, elapsed(start));
            throw new RuntimeException("Configuración no encontrada id=" + id);

        } catch (DynamoDbException e) {
            log.error("event=dynamo.update.failed configId={} table={} durationMs={}",
                    id, tableName, elapsed(start), e);
            throw new RuntimeException("No fue posible actualizar la Fondo id=" + id, e);
        }
    }

    @Override
    public List<FundModel> finAll(){
        try {
            List<FundModel> result = dynamoDbClient.scan(ScanRequest.builder()
                            .tableName(tableName)
                            .build()).items().stream()
                    .map(this::toModel)
                    .collect(Collectors.toList());

            log.debug("event=dynamo.scan.ok group={} count={} table={} durationMs={}",
                    "", result.size(), tableName, "elapsed()");

            return result;

        } catch (DynamoDbException e) {
            log.error("event=dynamo.scan.failed group={} table={} durationMs={}",
                    "group", tableName, "", e);
            throw new RuntimeException("No fue posible consultar Fondos", e);
        }
    }





    private Map<String, AttributeValue> toAttributeMap(FundModel model) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("PK",        stringAttr("CONFIG#" + model.getId().toString())); // 👈 agregar
        item.put("SK",        stringAttr("METADATA"));
        item.put(FIELD_ID,    stringAttr(model.getId().toString()));
        item.put(FIELD_NAME,  stringAttr(model.getName()));
        item.put(FIELD_MINAMOUNT, stringAttr(String.valueOf(model.getMinAmount())));
        item.put(FIELD_CATEGORY, stringAttr(model.getCategory()));
        item.put(FIELD_STATE, boolAttr(model.getState()));
        return item;
    }

    private FundModel toModel(Map<String, AttributeValue> item) {
        return FundModel.builder()
                .id(UUID.fromString(requireString(item, FIELD_ID)))
                .name(item.get(FIELD_NAME).s())
                .minAmount(Long.valueOf(item.get(FIELD_MINAMOUNT).s()))
                .category(item.get(FIELD_CATEGORY).s())
                .state(item.get(FIELD_STATE).bool())
                .build();
    }

    private static AttributeValue stringAttr(String value) {
        return AttributeValue.builder().s(value).build();
    }

    private static AttributeValue boolAttr(Boolean value) {
        return AttributeValue.builder().bool(value != null && value).build();
    }
    private static long elapsed(long startMs) {
        return System.currentTimeMillis() - startMs;
    }
    private static String requireString(Map<String, AttributeValue> item, String field) {
        AttributeValue attr = item.get(field);
        if (attr == null || attr.s() == null) {
            throw new IllegalStateException("Campo requerido ausente en DynamoDB: " + field);
        }
        return attr.s();
    }
}
