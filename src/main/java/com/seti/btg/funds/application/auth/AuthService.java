package com.seti.btg.funds.application.auth;

import com.seti.btg.funds.application.port.CognitoPort;
import com.seti.btg.funds.domain.model.AuthTokenModel;
import com.seti.btg.funds.domain.model.AuthUserModel;
import com.seti.btg.funds.domain.model.RefreshTokenModel;
import com.seti.btg.funds.domain.port.in.AuthUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService implements AuthUseCase {

    private final CognitoPort cognitoPort;

    @Override
    public AuthTokenModel login(AuthUserModel user) {
        return cognitoPort.authenticate(user);
    }

    @Override
    public String register(AuthUserModel user) {
        String userId = cognitoPort.signUp(user);
        return userId;
    }

    @Override
    public AuthTokenModel refresh(RefreshTokenModel refreshToken) {
        return cognitoPort.refresh(refreshToken);
    }
}
