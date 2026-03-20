package com.seti.btg.funds.domain.port.in;


import com.seti.btg.funds.domain.model.AuthTokenModel;
import com.seti.btg.funds.domain.model.AuthUserModel;
import com.seti.btg.funds.domain.model.RefreshTokenModel;

public interface AuthUseCase {
    AuthTokenModel login(AuthUserModel user);
    String register(AuthUserModel user);
    AuthTokenModel refresh(RefreshTokenModel refreshToken);
}
