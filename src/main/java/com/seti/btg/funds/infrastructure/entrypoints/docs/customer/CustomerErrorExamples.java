package com.seti.btg.funds.infrastructure.entrypoints.docs.customer;

public final class CustomerErrorExamples {

    private CustomerErrorExamples() {
    }

    public static final String EMAIL_ALREADY_EXISTS = """
        {
          "status": 400,
          "error": "Bad Request",
          "message": "El correo ya está registrado",
          "path": "/api/v1/customers",
          "timestamp": "2026-03-20T10:15:30"
        }
        """;

    public static final String INVALID_EMAIL_FORMAT = """
        {
          "status": 400,
          "error": "Bad Request",
          "message": "El email tiene un formato inválido",
          "path": "/api/v1/customers",
          "timestamp": "2026-03-20T10:15:30"
        }
        """;

    public static final String CUSTOMER_NOT_FOUND = """
        {
          "status": 404,
          "error": "Not Found",
          "message": "Cliente no encontrado",
          "path": "/api/v1/customers/{id}",
          "timestamp": "2026-03-20T10:15:30"
        }
        """;

    public static final String INVALID_UUID = """
        {
          "status": 400,
          "error": "Bad Request",
          "message": "El ID no tiene un formato UUID válido",
          "path": "/api/v1/customers/{id}",
          "timestamp": "2026-03-20T10:15:30"
        }
        """;
}