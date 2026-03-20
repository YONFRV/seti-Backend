package com.seti.btg.funds.infrastructure.entrypoints;



import com.seti.btg.funds.application.dto.request.AuthRequestDto;
import com.seti.btg.funds.application.dto.request.LoginRequestDto;
import com.seti.btg.funds.application.dto.request.RefreshRequestDto;
import com.seti.btg.funds.domain.model.AuthTokenModel;
import com.seti.btg.funds.domain.model.AuthUserModel;
import com.seti.btg.funds.domain.model.RefreshTokenModel;
import com.seti.btg.funds.domain.port.in.AuthUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthUseCase authUseCase;

    @PostMapping("/login")
    public ResponseEntity<AuthTokenModel> login(@Valid  @RequestBody LoginRequestDto request) {
        AuthTokenModel token = authUseCase.login(
                new AuthUserModel(request.getEmail(), request.getPassword() ,"")
        );
        return ResponseEntity.ok(token);
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid  @RequestBody AuthRequestDto request) {
        authUseCase.register(
                new AuthUserModel(request.getEmail(), request.getPassword(),request.getRole())
        );
        return ResponseEntity.status(201).build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthTokenModel> refresh(
            @Valid @RequestBody RefreshRequestDto request) {
        AuthTokenModel token = authUseCase.refresh(
                new RefreshTokenModel(request.getRefreshToken())
        );
        return ResponseEntity.ok(token);
    }

}