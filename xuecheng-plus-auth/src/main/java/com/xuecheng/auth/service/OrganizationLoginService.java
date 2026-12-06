package com.xuecheng.auth.service;

import com.xuecheng.auth.dto.LoginRequest;

public interface OrganizationLoginService {
    String login(LoginRequest request);
}
