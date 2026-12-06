package com.xuecheng.auth.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

public class StudentProfileVO {

    private final String userId;
    private final String username;
    private final String name;

    public StudentProfileVO(String userId, String username, String name) {
        this.userId = userId;
        this.username = username;
        this.name = name;
    }

    @JsonProperty("userid")
    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }
}
