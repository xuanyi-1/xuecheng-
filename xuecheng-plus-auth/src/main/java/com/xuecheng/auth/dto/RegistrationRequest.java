package com.xuecheng.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class RegistrationRequest {

    public static final String PHONE_PATTERN = "1[3-9][0-9]{9}";

    @NotBlank(message = "请输入手机号")
    @Pattern(regexp = PHONE_PATTERN, message = "手机号格式不正确")
    private String cellphone;

    @NotBlank(message = "请输入账号")
    @Pattern(regexp = "[A-Za-z0-9_]{4,32}", message = "账号需为4至32位字母、数字或下划线")
    private String username;

    @NotBlank(message = "请输入昵称")
    @Size(max = 45, message = "昵称最多45个字符")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    @Size(max = 45, message = "邮箱最多45个字符")
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "请输入密码")
    @Size(min = 8, max = 64, message = "密码需为8至64个字符")
    private String password;

    @JsonProperty(value = "confirmpwd", access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "请再次输入密码")
    @Size(max = 64, message = "确认密码最多64个字符")
    private String confirmPassword;

    @JsonProperty(value = "checkcodekey", access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "请先获取验证码")
    @Size(max = 36, message = "验证码凭据无效")
    private String checkCodeKey;

    @JsonProperty(value = "checkcode", access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "请输入验证码")
    @Pattern(regexp = "[0-9]{6}", message = "验证码须为6位数字")
    private String checkCode;

    public String getCellphone() {
        return cellphone;
    }

    public void setCellphone(String cellphone) {
        this.cellphone = cellphone;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public String getCheckCodeKey() {
        return checkCodeKey;
    }

    public void setCheckCodeKey(String checkCodeKey) {
        this.checkCodeKey = checkCodeKey;
    }

    public String getCheckCode() {
        return checkCode;
    }

    public void setCheckCode(String checkCode) {
        this.checkCode = checkCode;
    }
}
