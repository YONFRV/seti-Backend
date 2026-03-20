package com.seti.btg.funds.infrastructure.config;



import com.seti.btg.funds.infrastructure.exception.InvalidCredentialsException;
import jakarta.ws.rs.NotAuthorizedException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UserNotFoundException;

@Configuration
public class CognitoConfig {

    @Bean
    public CognitoIdentityProviderClient cognitoIdentityProviderClient() {
        try {
        return CognitoIdentityProviderClient.builder()
                .region(Region.US_EAST_1)
                .build();
        } catch (NotAuthorizedException | UserNotFoundException e) {
            throw new InvalidCredentialsException("Usuario o contraseña incorrectos");
        }
    }
}