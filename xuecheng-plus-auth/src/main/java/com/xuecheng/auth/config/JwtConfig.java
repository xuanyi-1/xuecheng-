package com.xuecheng.auth.config;

import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.util.Assert;

@Configuration
public class JwtConfig {

    public static final String ISSUER = "xuecheng-auth";
    public static final String AUDIENCE = "xuecheng-portal";

    @Bean
    public SecretKey portalJwtKey(@Value("${XC_AUTH_JWT_SECRET}") String secret) {
        byte[] bytes = Base64.getDecoder().decode(secret);
        Assert.isTrue(bytes.length >= 32, "JWT 签名密钥至少需要 32 字节");
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey portalJwtKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(portalJwtKey).build();
        OAuth2TokenValidator<Jwt> portalToken = jwt -> {
            if (jwt.getExpiresAt() != null && jwt.getAudience() != null
                    && jwt.getAudience().contains(AUDIENCE)) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        };
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(Arrays.asList(
            JwtValidators.createDefaultWithIssuer(ISSUER), portalToken
        )));
        return decoder;
    }
}
