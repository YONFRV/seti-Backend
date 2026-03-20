package com.seti.btg.funds.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthTokenModel {
    private final String accessToken;
    private final String idToken;
    private final String refreshToken;
    private final Integer expiresIn;
}
