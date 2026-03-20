package com.seti.btg.funds.infrastructure.adapters;

import com.seti.btg.funds.domain.model.CustomerModel;
import com.seti.btg.funds.domain.repository.CustomerRepository;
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
    public class CustomerRepositoryAdapter implements CustomerRepository {

        private static final Logger log = LoggerFactory.getLogger(CustomerRepositoryAdapter.class);

        private static final String FIELD_ID                = "id";
        private static final String FIELD_NAME              = "name";
        private static final String FIELD_EMAIL             = "email";
        private static final String FIELD_PHONE             = "phone";
        private static final String FIELD_AVAILABLE_BALANCE = "availableBalance";
        private static final String FIELD_PK    = "PK";
        private static final String FIELD_SK    = "SK";
        private static final String PK_PREFIX   = "CUSTOMER#";
        private static final String SK_VALUE    = "METADATA";

        private final DynamoDbClient dynamoDbClient;
        private final String tableName;

        public CustomerRepositoryAdapter(
                DynamoDbClient dynamoDbClient,
                @Value("${aws.dynamodb.table-customers}") String tableName) {
            this.dynamoDbClient = dynamoDbClient;
            this.tableName = tableName;
        }


        @Override
        public CustomerModel save(CustomerModel customerModel) {
            boolean isNew = customerModel.getId() == null;
            if (isNew) {
                customerModel.setId(UUID.randomUUID());
            }

            String customerId = customerModel.getId().toString();
            long start = System.currentTimeMillis();

            try {
                dynamoDbClient.putItem(PutItemRequest.builder()
                        .tableName(tableName)
                        .item(toAttributeMap(customerModel))
                        .build());

           log.debug("event=dynamo.put.ok action={} customerId={} table={} durationMs={}",
                        isNew ? "insert" : "update", customerId, tableName, elapsed(start));

                return customerModel;

            } catch (DynamoDbException e) {
          log.error("event=dynamo.put.failed customerId={} table={} durationMs={}",
                        customerId, tableName, elapsed(start), e);

            throw new PersistenceException(
                        "No fue posible guardar el customerModel id=" + customerId, e);
            }
        }

        @Override
        public void deleteById(UUID id) {
            long start = System.currentTimeMillis();

            try {
                dynamoDbClient.deleteItem(DeleteItemRequest.builder()
                        .tableName(tableName)
                        .key(Map.of(FIELD_ID, stringAttr(id.toString())))
                        .build());

                log.debug("event=dynamo.delete.ok customerId={} table={} durationMs={}",
                        id, tableName, elapsed(start));

            } catch (DynamoDbException e) {
                log.error("event=dynamo.delete.failed customerId={} table={} durationMs={}",
                        id, tableName, elapsed(start), e);
                throw new PersistenceException(
                        "No fue posible eliminar el customer id=" + id, e);
            }
        }

     @Override
        public Optional<CustomerModel> findById(UUID id) {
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
                log.debug("event=dynamo.getItem.ok customerId={} found={} table={} durationMs={}",
                        id, found, tableName, elapsed(start));

                return found ? Optional.of(toCustomer(item)) : Optional.empty();

            } catch (DynamoDbException e) {
                log.error("event=dynamo.getItem.failed customerId={} table={} durationMs={}",
                        id, tableName, elapsed(start), e);
                throw new PersistenceException(
                        "No fue posible consultar el customer id=" + id, e);
            }
        }

        @Override
        public List<CustomerModel> findAll() {
            long start = System.currentTimeMillis();

            try {
                List<CustomerModel> result = dynamoDbClient.scan(ScanRequest.builder()
                                .tableName(tableName)
                                .build()).items().stream()
                        .map(this::toCustomer)
                        .collect(Collectors.toList());
            if (result.isEmpty()) {
                    log.warn("event=dynamo.scan.emptyResult table={} durationMs={}",
                            tableName, elapsed(start));
                } else {
                    log.debug("event=dynamo.scan.ok count={} table={} durationMs={}",
                            result.size(), tableName, elapsed(start));
                }

                return result;

            } catch (DynamoDbException e) {
                log.error("event=dynamo.scan.failed table={} durationMs={}",
                        tableName, elapsed(start), e);
                throw new PersistenceException(
                        "No fue posible listar los customers", e);
            }
        }

        @Override
        public Optional<CustomerModel> findByEmailIgnoreCase(String email) {
            String normalized = normalizeEmail(email);
            String emailMask  = maskEmail(normalized);
            long start = System.currentTimeMillis();

            try {
         Optional<CustomerModel> result = dynamoDbClient.scan(ScanRequest.builder()
                                .tableName(tableName)
                                .filterExpression(FIELD_EMAIL + " = :email")
                                .expressionAttributeValues(Map.of(":email", stringAttr(normalized)))
                                .build()).items().stream()
                        .findFirst()
                        .map(this::toCustomer);

                log.debug("event=dynamo.scanByEmail.ok emailMask={} found={} table={} durationMs={}",
                        emailMask, result.isPresent(), tableName, elapsed(start));

                return result;

            } catch (DynamoDbException e) {
                log.error("event=dynamo.scanByEmail.failed emailMask={} table={} durationMs={}",
                        emailMask, tableName, elapsed(start), e);
                throw new PersistenceException(
                        "No fue posible buscar customer por email", e);
            }
        }

        @Override
        public boolean existsByEmailIgnoreCase(String email) {
            // Reutiliza findByEmailIgnoreCase — el log ya está ahí, no duplicar.
            return findByEmailIgnoreCase(email).isPresent();
        }

        @Override
        public boolean existsByPhone(String phone) {
            String normalized = normalizePhone(phone);
            String phoneMask  = maskPhone(normalized);
            long start = System.currentTimeMillis();

            try {
                boolean exists = !dynamoDbClient.scan(ScanRequest.builder()
                        .tableName(tableName)
                        .filterExpression(FIELD_PHONE + " = :phone")
                        .expressionAttributeValues(Map.of(":phone", stringAttr(normalized)))
                        .build()).items().isEmpty();

                log.debug("event=dynamo.scanByPhone.ok phoneMask={} exists={} table={} durationMs={}",
                        phoneMask, exists, tableName, elapsed(start));

                return exists;

            } catch (DynamoDbException e) {
                log.error("event=dynamo.scanByPhone.failed phoneMask={} table={} durationMs={}",
                        phoneMask, tableName, elapsed(start), e);
                throw new PersistenceException(
                        "No fue posible verificar existencia por teléfono", e);
            }
        }

        private Map<String, AttributeValue> toAttributeMap(CustomerModel customerModel) {
            Map<String, AttributeValue> item = new HashMap<>();
            item.put("PK",                   stringAttr("CUSTOMER#" + customerModel.getId().toString())); // 👈 agregar
            item.put("SK",                   stringAttr("METADATA"));
            item.put(FIELD_ID,                stringAttr(customerModel.getId().toString()));
            item.put(FIELD_NAME,              stringAttr(customerModel.getName()));
            item.put(FIELD_EMAIL,             stringAttr(normalizeEmail(customerModel.getEmail())));
            item.put(FIELD_PHONE,             stringAttr(normalizePhone(customerModel.getPhone())));
            item.put(FIELD_AVAILABLE_BALANCE, numberAttr(customerModel.getAvailableBalance()));
            return item;
        }

        private CustomerModel toCustomer(Map<String, AttributeValue> item) {
            return CustomerModel.builder()
                    .id(UUID.fromString(requireString(item, FIELD_ID)))
                    .name(requireString(item, FIELD_NAME))
                    .email(requireString(item, FIELD_EMAIL))
                    .phone(requireString(item, FIELD_PHONE))
                    .availableBalance(Long.parseLong(requireNumber(item, FIELD_AVAILABLE_BALANCE)))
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

        private static String requireNumber(Map<String, AttributeValue> item, String field) {
            AttributeValue attr = item.get(field);
            if (attr == null || attr.n() == null) {
                throw new IllegalStateException("Campo numérico requerido ausente en DynamoDB: " + field);
            }
            return attr.n();
        }


        private static String normalizeEmail(String email) {
            return email.trim().toLowerCase();
        }

        private static String normalizePhone(String phone) {
            return phone.trim().replaceAll("\\s+", "");
        }

        private static String maskEmail(String email) {
            int at = email.indexOf('@');
            if (at < 0) return "***";
            String local        = email.substring(0, Math.min(3, at)) + "***";
            String domain       = email.substring(at + 1);
            String domainMasked = (domain.length() > 3 ? domain.substring(0, 3) : domain) + "***";
            return local + "@" + domainMasked;
        }

        private static String maskPhone(String phone) {
            if (phone.length() < 4) return "***";
            return phone.substring(0, 3) + "***" + phone.charAt(phone.length() - 1);
        }

        private static long elapsed(long startMs) {
            return System.currentTimeMillis() - startMs;
        }
    }

