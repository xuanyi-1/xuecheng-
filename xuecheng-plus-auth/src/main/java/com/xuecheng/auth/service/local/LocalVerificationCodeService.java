package com.xuecheng.auth.service.local;

import com.xuecheng.auth.dto.RegistrationRequest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

@Component
@Profile("local")
public class LocalVerificationCodeService {

    private static final Logger log = LoggerFactory.getLogger(LocalVerificationCodeService.class);

    private static final int MAX_ATTEMPTS = 5;
    private static final int MAX_CHALLENGES = 500;
    private static final int CODE_TTL_SECONDS = 300;
    private static final int RESEND_INTERVAL_SECONDS = 30;

    private final SecureRandom random = new SecureRandom();
    private final Map<String, Challenge> challenges = new HashMap<>();

    public synchronized String issue(String phone) {
        if (!phone.matches(RegistrationRequest.PHONE_PATTERN)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "手机号格式不正确");
        }

        Instant now = Instant.now();
        challenges.values().removeIf(item -> !item.reserved && !now.isBefore(item.expiresAt));

        Challenge previous = challenges.get(phone);
        if (previous != null && previous.reserved) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "注册正在处理中，请稍后重试");
        }
        if (previous != null && now.isBefore(previous.resendAt)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "请在" + RESEND_INTERVAL_SECONDS + "秒后重试");
        }
        if (previous == null && challenges.size() >= MAX_CHALLENGES) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "请求过多，请稍后重试");
        }

        String key = UUID.randomUUID().toString();
        String code = String.format(Locale.ROOT, "%06d", random.nextInt(1_000_000));
        challenges.put(phone, new Challenge(key, code, now));
        log.info("Local registration code: key={}, code={}", key, code);
        return key;
    }

    public synchronized boolean reserveForRegistration(String phone, String key, String answer) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()
                || !TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException("验证码校验需要注册事务");
        }

        Challenge current = challenges.get(phone);
        if (current == null || current.reserved || current.code == null
                || !current.key.equals(key) || current.attempts >= MAX_ATTEMPTS) {
            return false;
        }
        if (!Instant.now().isBefore(current.expiresAt)) {
            challenges.remove(phone);
            return false;
        }
        if (!current.code.equals(answer)) {
            current.attempts++;
            return false;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                finishRegistration(current, status);
            }
        });
        current.reserved = true;
        return true;
    }

    private synchronized void finishRegistration(Challenge challenge, int status) {
        // 只有确认回滚才释放验证码供重试。提交结果未知时，按已使用处理。
        if (status != TransactionSynchronization.STATUS_ROLLED_BACK) {
            challenge.code = null;
        }
        challenge.reserved = false;
    }

    private static class Challenge {

        private final String key;
        private String code;
        private final Instant expiresAt;
        private final Instant resendAt;
        private int attempts;
        private boolean reserved;

        private Challenge(String key, String code, Instant now) {
            this.key = key;
            this.code = code;
            this.expiresAt = now.plusSeconds(CODE_TTL_SECONDS);
            this.resendAt = now.plusSeconds(RESEND_INTERVAL_SECONDS);
        }
    }
}
