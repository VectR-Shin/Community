package io.github.vectr.community.common.cookie;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

@Component
public class ViewCookieManager {

    @Value("${community.cookie.view.secure}")
    private boolean secure;

    @Value("${community.cookie.view.max-age}")
    private Duration maxAge;

    // UUID 유효성 검증
    public boolean isValidUuid(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }

        try {// UUID 형식 검증
            return UUID.fromString(value)
                    .toString()
                    .equalsIgnoreCase(value);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // 새로운 UUID 생성
    public String generateUuid() {
        return UUID.randomUUID().toString();
    }

    // 조회수 집계용 쿠키 생성
    public ResponseCookie createCookie(
            ViewCookieType type,
            String uuid
    ) {
        return ResponseCookie
                .from(type.getCookieName(), uuid)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge)
                .build();
    }
}