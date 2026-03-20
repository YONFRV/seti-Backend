package com.seti.btg.funds.domain.usecase;

import com.seti.btg.funds.domain.model.AuthTokenModel;
import com.seti.btg.funds.domain.model.AuthUserModel;

public interface AuthUseCase {
    AuthTokenModel login(AuthUserModel user);
    void register(AuthUserModel user);
    AuthTokenModel refresh(String refreshToken); // ← nuevo
}
