package com.xuecheng.auth.security;

import com.xuecheng.auth.entity.XcUser;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.util.StringUtils;

public class StudentPrincipal extends User {

    private final String userId;
    private final String displayName;

    public StudentPrincipal(XcUser account) {
        super(account.getUsername(), account.getPassword(),
                AuthorityUtils.createAuthorityList("ROLE_STUDENT"));
        this.userId = account.getId();
        this.displayName = StringUtils.hasText(account.getNickname())
                ? account.getNickname() : account.getUsername();
    }

    public String getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }
}
