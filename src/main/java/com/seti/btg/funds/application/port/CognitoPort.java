package com.seti.btg.funds.application.port;

import com.seti.btg.funds.domain.model.AuthTokenModel;
import com.seti.btg.funds.domain.model.AuthUserModel;
import com.seti.btg.funds.domain.model.RefreshTokenModel;

public interface CognitoPort {
    AuthTokenModel authenticate(AuthUserModel user);
    String signUp(AuthUserModel user);
    AuthTokenModel refresh(RefreshTokenModel refreshToken);
}

