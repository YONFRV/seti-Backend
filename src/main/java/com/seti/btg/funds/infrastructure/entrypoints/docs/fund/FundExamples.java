package com.seti.btg.funds.infrastructure.entrypoints.docs.fund;

public final class FundExamples {

    private FundExamples() {}

    public static final String CREATE_RESPONSE = """
        {
          "id": "f1a2b3c4",
          "name": "Fondo Premium",
          "minAmount": 100000,
          "category": "Renta fija",
          "state": true
        }
        """;

    public static final String GET_BY_ID_RESPONSE = CREATE_RESPONSE;

    public static final String GET_ALL_RESPONSE = """
        [
          {
            "id": "f1",
            "name": "Fondo A",
            "minAmount": 50000,
            "category": "Acciones",
            "state": true
          },
          {
            "id": "f2",
            "name": "Fondo B",
            "minAmount": 100000,
            "category": "Renta fija",
            "state": true
          }
        ]
        """;
}
