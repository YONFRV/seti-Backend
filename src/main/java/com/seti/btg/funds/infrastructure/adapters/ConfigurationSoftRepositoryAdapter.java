package com.seti.btg.funds.infrastructure.adapters;

import com.seti.btg.funds.domain.model.ConfigurationSoftModel;
import com.seti.btg.funds.domain.repository.ConfigurationSoftRepository;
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
public class ConfigurationSoftRepositoryAdapter implements ConfigurationSoftRepository {

    private static final Logger log = LoggerFactory.getLogger(ConfigurationSoftRepositoryAdapter.class);

    private static final String FIELD_ID    = "id";
    private static final String FIELD_NAME  = "name";
    private static final String FIELD_GROUP = "group";
    private static final String FIELD_VALUE = "value";
    private static final String FIELD_STATE = "state";
    private static final String FIELD_PK    = "PK";
    private static final String FIELD_SK    = "SK";
    private static final String PK_PREFIX   = "CONFIG#";
    private static final String SK_VALUE    = "METADATA";


    private final DynamoDbClient dynamoDbClient;
    private final String tableName;

    public ConfigurationSoftRepositoryAdapter(
            DynamoDbClient dynamoDbClient,
            @Value("${aws.dynamodb.table-configuration}") String tableName) {
        this.dynamoDbClient = dynamoDbClient;
        this.tableName = tableName;
    }

    @Override
    public ConfigurationSoftModel save(ConfigurationSoftModel model) {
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

            log.debug("event=dynamo.put.ok configId={} table={} durationMs={}",
                    id, tableName, elapsed(start));

            return model;

        } catch (DynamoDbException e) {
            log.error("event=dynamo.put.failed configId={} table={} durationMs={}",
                    id, tableName, elapsed(start), e);
            throw new RuntimeException("No fue posible guardar la configuración id=" + id, e);
        }
    }

    @Override
    public Optional<ConfigurationSoftModel> findById(UUID id) {
        long start = System.currentTimeMillis();
        try {
            Map<String, AttributeValue> item = dynamoDbClient.getItem(GetItemRequest.builder()
                    .tableName(tableName)
                    .key(Map.of(
                            FIELD_PK, stringAttr(PK_PREFIX + id),
                            FIELD_SK, stringAttr(SK_VALUE)
                    ))
                    .build()).item();

            boolean found = item != null && !item.isEmpty();
            log.debug("event=dynamo.getItem.ok configurationSoftId={} found={} table={} durationMs={}",
                    id, found, tableName, elapsed(start));

            return found ? Optional.of(toModel(item)) : Optional.empty();

        } catch (DynamoDbException e) {
            log.error("event=dynamo.getItem.failed configurationSoftId={} table={} durationMs={}",
                    id, tableName, elapsed(start), e);
            throw new PersistenceException(
                    "No fue posible consultar el configurationSoftId id=" + id, e);
        }
    }

    @Override
    public List<ConfigurationSoftModel> findAllByGroup(String group) {
        long start = System.currentTimeMillis();

        try {
            List<ConfigurationSoftModel> result = dynamoDbClient.scan(ScanRequest.builder()
                            .tableName(tableName)
                            .filterExpression("#grp = :group")
                            .expressionAttributeNames(Map.of("#grp", FIELD_GROUP)) // "group" es reservado en DynamoDB
                            .expressionAttributeValues(Map.of(":group", stringAttr(group)))
                            .build()).items().stream()
                    .map(this::toModel)
                    .collect(Collectors.toList());

            log.debug("event=dynamo.scan.ok group={} count={} table={} durationMs={}",
                    group, result.size(), tableName, elapsed(start));

            return result;

        } catch (DynamoDbException e) {
            log.error("event=dynamo.scan.failed group={} table={} durationMs={}",
                    group, tableName, elapsed(start), e);
            throw new RuntimeException("No fue posible consultar configuraciones por grupo=" + group, e);
        }
    }


    @Override
    public ConfigurationSoftModel update(ConfigurationSoftModel model) {
        UUID id = model.getId(); // ✅ aquí se obtiene el ID del modelo
        long start = System.currentTimeMillis();

        try {
            dynamoDbClient.updateItem(UpdateItemRequest.builder()
                    .tableName(tableName)
                    .key(Map.of(
                            FIELD_PK, stringAttr(PK_PREFIX + id), // usa el id extraído
                            FIELD_SK, stringAttr(SK_VALUE)
                    ))
                    .updateExpression("""
                SET #name = :name,
                    #grp  = :group,
                    #val  = :value,
                    #st = :state
                """)
                    .expressionAttributeNames(Map.of(
                            "#name", FIELD_NAME,
                            "#grp",  FIELD_GROUP,
                            "#val",  FIELD_VALUE,
                            "#st",   FIELD_STATE
                    ))
                    .expressionAttributeValues(Map.of(
                            ":name",  stringAttr(model.getName()),
                            ":group", stringAttr(model.getGroup()),
                            ":value", stringAttr(model.getValue()),
                            ":state", boolAttr(model.getState())
                    ))
                    .conditionExpression("attribute_exists(PK)")
                    .build());

            log.debug("event=dynamo.update.ok configId={} table={} durationMs={}",
                    id, tableName, elapsed(start));

            return model;

        } catch (ConditionalCheckFailedException e) {
            log.warn("event=dynamo.update.notFound configId={} table={} durationMs={}",
                    id, tableName, elapsed(start));
            throw new RuntimeException("Configuración no encontrada id=" + id);

        } catch (DynamoDbException e) {
            log.error("event=dynamo.update.failed configId={} table={} durationMs={}",
                    id, tableName, elapsed(start), e);
            throw new RuntimeException("No fue posible actualizar la configuración id=" + id, e);
        }
    }


    private Map<String, AttributeValue> toAttributeMap(ConfigurationSoftModel model) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("PK",        stringAttr("CONFIG#" + model.getId().toString())); // 👈 agregar
        item.put("SK",        stringAttr("METADATA"));
        item.put(FIELD_ID,    stringAttr(model.getId().toString()));
        item.put(FIELD_NAME,  stringAttr(model.getName()));
        item.put(FIELD_GROUP, stringAttr(model.getGroup()));
        item.put(FIELD_VALUE, stringAttr(model.getValue()));
        item.put(FIELD_STATE, boolAttr(model.getState()));
        return item;
    }



    private ConfigurationSoftModel toModel(Map<String, AttributeValue> item) {
        return ConfigurationSoftModel.builder()
                .id(UUID.fromString(item.get(FIELD_ID).s()))
                .name(item.get(FIELD_NAME).s())
                .group(item.get(FIELD_GROUP).s())
                .value(item.get(FIELD_VALUE).s())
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
}
