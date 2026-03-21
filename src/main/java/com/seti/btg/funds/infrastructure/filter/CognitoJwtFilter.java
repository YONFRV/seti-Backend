package com.seti.btg.funds.infrastructure.filter;


import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.seti.btg.funds.infrastructure.exception.GlobalExceptionHandler;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class CognitoJwtFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(CognitoJwtFilter.class);

    @Value("${cognito.user-pool-id}")
    private String userPoolId;

    @Value("${cognito.region:us-east-1}")
    private String region;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = header.substring(7);
            SignedJWT jwt = SignedJWT.parse(token);
            JWTClaimsSet claims = jwt.getJWTClaimsSet();

            List<String> groups = claims.getStringListClaim("cognito:groups");

            log.info(">>> FILTER URI: {}", request.getRequestURI());
            log.info(">>> FILTER groups: {}", groups);
            List<SimpleGrantedAuthority> authorities = groups == null
                    ? List.of()
                    : groups.stream()
                    .map(g -> new SimpleGrantedAuthority("ROLE_" + g))
                    .toList();
            log.info(">>> FILTER authorities: {}", authorities);

            String username = claims.getStringClaim("cognito:username");

            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(username, null, authorities);

            SecurityContextHolder.getContext().setAuthentication(auth);
            log.info(">>> FILTER auth set: {}", SecurityContextHolder.getContext().getAuthentication());

        } catch (Exception e) {
            log.error(">>> FILTER error: {}", e.getMessage());

            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
