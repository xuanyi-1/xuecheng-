package com.xuecheng.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class LoginRequest {
    @NotBlank(message = "请输入账号")
    @Size(max = 45, message = "账号最多45个字符")
    private String username;

    @NotBlank(message = "请输入密码")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(max = 72, message = "密码最多72个字符")
    private String password;


    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

}
