package com.seti.btg.funds.infrastructure.entrypoints.docs.fund;

public final class FundErrorExamples {

    private FundErrorExamples() {}

    public static final String INVALID_REQUEST = """
        {
          "status": 400,
          "error": "Bad Request",
          "message": "Datos inválidos",
          "path": "/api/v1/funds",
          "timestamp": "2026-03-20T10:15:30"
        }
        """;

    public static final String FUND_NOT_FOUND = """
        {
          "status": 404,
          "error": "Not Found",
          "message": "Fondo no encontrado",
          "path": "/api/v1/funds/{id}",
          "timestamp": "2026-03-20T10:15:30"
        }
        """;

    public static final String INVALID_UUID = """
        {
          "status": 400,
          "error": "Bad Request",
          "message": "UUID inválido",
          "path": "/api/v1/funds/{id}",
          "timestamp": "2026-03-20T10:15:30"
        }
        """;
}