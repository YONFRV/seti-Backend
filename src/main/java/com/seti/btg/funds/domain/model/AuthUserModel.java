package com.seti.btg.funds.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthUserModel {
    private final String email;
    private final String password;
    private final String Role;
}
