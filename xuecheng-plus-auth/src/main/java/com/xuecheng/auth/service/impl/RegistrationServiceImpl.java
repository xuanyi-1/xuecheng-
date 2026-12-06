package com.xuecheng.auth.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xuecheng.auth.dto.RegistrationRequest;
import com.xuecheng.auth.entity.XcRole;
import com.xuecheng.auth.entity.XcUser;
import com.xuecheng.auth.entity.XcUserRole;
import com.xuecheng.auth.mapper.XcRoleMapper;
import com.xuecheng.auth.mapper.XcUserMapper;
import com.xuecheng.auth.mapper.XcUserRoleMapper;
import com.xuecheng.auth.service.RegistrationService;
import com.xuecheng.auth.service.local.LocalVerificationCodeService;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
@Profile("local")
public class RegistrationServiceImpl implements RegistrationService {

    private static final String STUDENT_ROLE = "student";
    private static final String STUDENT_TYPE = "101001";
    private static final String ACTIVE_STATUS = "1";
    private static final int BCRYPT_PASSWORD_MAX_BYTES = 72;

    private final XcUserMapper userMapper;
    private final XcRoleMapper roleMapper;
    private final XcUserRoleMapper userRoleMapper;
    private final LocalVerificationCodeService verificationCodes;
    private final PasswordEncoder passwordEncoder;

    public RegistrationServiceImpl(XcUserMapper userMapper, XcRoleMapper roleMapper,
                                   XcUserRoleMapper userRoleMapper,
                                   LocalVerificationCodeService verificationCodes,
                                   PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
        this.verificationCodes = verificationCodes;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void createStudent(RegistrationRequest request) {
        validateRegistration(request);

        XcRole studentRole = roleMapper.selectOne(Wrappers.<XcRole>lambdaQuery()
            .select(XcRole::getId)
            .eq(XcRole::getRoleCode, STUDENT_ROLE)
            .eq(XcRole::getStatus, ACTIVE_STATUS));
        if (studentRole == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "学生角色暂不可用");
        }

        LocalDateTime registeredAt = LocalDateTime.now();
        XcUser user = new XcUser();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname().trim());
        user.setName(request.getUsername());
        user.setCellphone(request.getCellphone());
        user.setEmail(StringUtils.hasText(request.getEmail()) ? request.getEmail().trim() : null);
        user.setUtype(STUDENT_TYPE);
        user.setStatus(ACTIVE_STATUS);
        user.setCreateTime(registeredAt);

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "账号已存在", error);
        }

        XcUserRole userRole = new XcUserRole();
        userRole.setId(UUID.randomUUID().toString());
        userRole.setUserId(user.getId());
        userRole.setRoleId(studentRole.getId());
        userRole.setCreateTime(registeredAt);
        userRoleMapper.insert(userRole);
    }

    private void validateRegistration(RegistrationRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "两次密码不一致");
        }
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > BCRYPT_PASSWORD_MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "密码超过72字节");
        }
        if (containsSupplementaryCharacter(request.getNickname())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "昵称暂不支持表情等四字节字符");
        }
        if (containsSupplementaryCharacter(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "邮箱暂不支持四字节字符");
        }
        if (!verificationCodes.reserveForRegistration(
                request.getCellphone(), request.getCheckCodeKey(), request.getCheckCode())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "验证码错误、失效、已使用或正在处理");
        }
    }

    private boolean containsSupplementaryCharacter(String value) {
        return value != null && value.codePoints().anyMatch(Character::isSupplementaryCodePoint);
    }
}
