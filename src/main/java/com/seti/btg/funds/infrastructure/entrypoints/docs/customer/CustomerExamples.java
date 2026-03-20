package com.seti.btg.funds.infrastructure.entrypoints.docs.customer;

public final class CustomerExamples {

    private CustomerExamples() {
    }

    public static final String CREATE_RESPONSE = """
        {
          "id": "3d5271f9-6eab-4388-8150-3dcccc2cf0f8",
          "name": "Yon Fredy Romero",
          "email": "yon@example.com",
          "balance": 0
        }
        """;

    public static final String GET_BY_ID_RESPONSE = """
        {
          "id": "3d5271f9-6eab-4388-8150-3dcccc2cf0f8",
          "name": "Yon Fredy Romero",
          "email": "yon@example.com",
          "balance": 1500
        }
        """;

    public static final String GET_BY_EMAIL_RESPONSE = """
        {
          "id": "3d5271f9-6eab-4388-8150-3dcccc2cf0f8",
          "name": "Yon Fredy Romero",
          "email": "yon@example.com",
          "balance": 1500
        }
        """;
}