package com.xuecheng.auth.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xuecheng.auth.entity.XcUser;
import com.xuecheng.auth.mapper.XcUserMapper;
import com.xuecheng.auth.security.StudentPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class StudentUserDetailsServiceImpl implements UserDetailsService {

    private static final String STUDENT_TYPE = "101001";
    private static final String ACTIVE_STATUS = "1";

    private final XcUserMapper users;

    public StudentUserDetailsServiceImpl(XcUserMapper users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        XcUser account = users.selectOne(Wrappers.<XcUser>lambdaQuery()
            .select(XcUser::getId, XcUser::getUsername, XcUser::getPassword, XcUser::getNickname)
            .eq(XcUser::getUsername, username)
            .eq(XcUser::getUtype, STUDENT_TYPE)
            .eq(XcUser::getStatus, ACTIVE_STATUS));
        if (account == null || !StringUtils.hasText(account.getPassword())) {
            throw new UsernameNotFoundException("账号或密码错误");
        }
        return new StudentPrincipal(account);
    }
}
