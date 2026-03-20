package com.seti.btg.funds.domain.repository;

import com.seti.btg.funds.domain.model.AuthTokenModel;
import com.seti.btg.funds.domain.model.AuthUserModel;
import com.seti.btg.funds.domain.model.RefreshTokenModel;

public interface  AuthUseCaseRepository {
    AuthTokenModel login(AuthUserModel user);
    void register(AuthUserModel user);
    AuthTokenModel refresh(RefreshTokenModel refreshToken);
}
