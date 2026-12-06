package com.xuecheng.auth.service.impl;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.xuecheng.auth.config.JwtConfig;
import com.xuecheng.auth.dto.LoginRequest;
import com.xuecheng.auth.dto.OrganizationAccount;
import com.xuecheng.auth.mapper.XcUserMapper;
import com.xuecheng.auth.service.OrganizationLoginService;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrganizationLoginServiceImpl implements OrganizationLoginService {
    private final XcUserMapper users;
    private final PasswordEncoder passwords;
    private final SecretKey key;
    private final String missingAccountHash;

    public OrganizationLoginServiceImpl(XcUserMapper users, PasswordEncoder passwords, SecretKey key) {
        this.users = users;
        this.passwords = passwords;
        this.key = key;
        this.missingAccountHash = passwords.encode(UUID.randomUUID().toString());
    }

    @Override
    public String login(LoginRequest request) {
        String password = request.getPassword();
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw invalidCredentials();
        }

        List<OrganizationAccount> memberships = users.findOrganizationAccounts(request.getUsername().trim());
        OrganizationAccount account = memberships.size() == 1 ? memberships.get(0) : null;
        boolean hasCredentials = account != null && StringUtils.hasText(account.getPassword());
        String hash = hasCredentials ? account.getPassword() : missingAccountHash;
        if (!passwords.matches(password, hash) || !hasCredentials || !validCompanyId(account.getCompanyId())) {
            throw invalidCredentials();
        }

        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(account.getId())
                .issuer(JwtConfig.ISSUER)
                .audience("xuecheng-admin")
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(1800)))
                .claim("preferred_username", account.getUsername())
                .claim("company_id", account.getCompanyId())
                .claim("scope", "course:manage")
                .build();
        try {
            SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
            jwt.sign(new MACSigner(key.getEncoded()));
            return jwt.serialize();
        } catch (JOSEException error) {
            throw new IllegalStateException("机构登录令牌签发失败", error);
        }
    }

    private boolean validCompanyId(String id) {
        try {
            return Long.parseLong(id) > 0;
        } catch (NumberFormatException error) {
            return false;
        }
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "机构账号或密码错误");
    }
}
