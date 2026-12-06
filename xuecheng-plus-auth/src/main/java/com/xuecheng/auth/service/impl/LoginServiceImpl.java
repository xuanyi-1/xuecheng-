package com.xuecheng.auth.service.impl;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.xuecheng.auth.config.JwtConfig;
import com.xuecheng.auth.dto.LoginRequest;
import com.xuecheng.auth.security.StudentPrincipal;
import com.xuecheng.auth.service.LoginService;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LoginServiceImpl implements LoginService {

    private static final int TOKEN_SECONDS = 1800;
    private static final int BCRYPT_MAX_BYTES = 72;

    private final AuthenticationManager authenticationManager;
    private final SecretKey portalJwtKey;

    public LoginServiceImpl(AuthenticationManager authenticationManager, SecretKey portalJwtKey) {
        this.authenticationManager = authenticationManager;
        this.portalJwtKey = portalJwtKey;
    }

    @Override
    public String login(LoginRequest request) {
        String password = request.getPassword();
        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "账号或密码错误");
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername().trim(), password)
            );
        } catch (AuthenticationException error) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "账号或密码错误", error);
        }

        StudentPrincipal student = (StudentPrincipal) authentication.getPrincipal();
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(student.getUserId())
                .issuer(JwtConfig.ISSUER)
                .audience(JwtConfig.AUDIENCE)
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(TOKEN_SECONDS)))
                .claim("preferred_username", student.getUsername())
                .claim("name", student.getDisplayName())
                .build();

        try {
            SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
            jwt.sign(new MACSigner(portalJwtKey.getEncoded()));
            return jwt.serialize();
        } catch (JOSEException error) {
            throw new IllegalStateException("签发登录令牌失败", error);
        }
    }
}
