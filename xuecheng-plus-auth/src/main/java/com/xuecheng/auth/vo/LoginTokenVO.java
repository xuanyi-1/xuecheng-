package com.xuecheng.auth.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LoginTokenVO {

    private final String accessToken;

    public LoginTokenVO(String accessToken) {
        this.accessToken = accessToken;
    }

    @JsonProperty("access_token")
    public String getAccessToken() {
        return accessToken;
    }
}
