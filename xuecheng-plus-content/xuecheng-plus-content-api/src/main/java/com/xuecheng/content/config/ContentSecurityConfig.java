package com.xuecheng.content.config;

import java.util.Arrays;
import java.util.Base64;
import javax.crypto.spec.SecretKeySpec;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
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
@EnableWebSecurity
@SecurityScheme(name = "organizationJwt", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class ContentSecurityConfig extends WebSecurityConfigurerAdapter {

    @Bean
    public JwtDecoder contentJwtDecoder(@Value("${XC_AUTH_JWT_SECRET}") String secret) {
        byte[] bytes = Base64.getDecoder().decode(secret);
        Assert.isTrue(bytes.length >= 32, "JWT 签名密钥至少需要 32 字节");
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(
                new SecretKeySpec(bytes, "HmacSHA256")).build();
        OAuth2TokenValidator<Jwt> adminToken = jwt -> {
            if (jwt.getExpiresAt() != null && jwt.getAudience() != null
                    && jwt.getAudience().contains("xuecheng-admin") && hasCompanyId(jwt)) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        };
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(Arrays.asList(
                JwtValidators.createDefaultWithIssuer("xuecheng-auth"), adminToken)));
        return decoder;
    }

    private boolean hasCompanyId(Jwt jwt) {
        Object companyId = jwt.getClaims().get("company_id");
        if (!(companyId instanceof String)) {
            return false;
        }
        try {
            return Long.parseLong((String) companyId) > 0;
        } catch (NumberFormatException error) {
            return false;
        }
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.csrf().disable()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and().authorizeRequests()
                .antMatchers("/error").permitAll()
                .antMatchers(HttpMethod.GET, "/actuator/health", "/actuator/health/**", "/actuator/info").permitAll()
                .antMatchers(HttpMethod.GET, "/system/dictionary/all", "/v3/api-docs", "/v3/api-docs/**",
                        "/swagger-ui.html", "/swagger-ui/**").permitAll()
                .antMatchers("/course", "/course/**", "/course-category/**", "/teachplan", "/teachplan/**", "/courseTeacher", "/courseTeacher/**").hasAuthority("SCOPE_course:manage")
                .anyRequest().denyAll()
                .and().oauth2ResourceServer().jwt();
    }
}
