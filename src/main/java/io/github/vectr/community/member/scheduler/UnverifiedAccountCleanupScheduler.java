package io.github.vectr.community.member.scheduler;

import io.github.vectr.community.config.security.oauth2.keycloak.KeycloakAdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class UnverifiedAccountCleanupScheduler {

    private final KeycloakAdminService keycloakAdminService;

    @Value("${community.keycloak.unverified-account.expiration}")
    private Duration expiration;

    @Scheduled(
            cron = "${community.scheduler.cleanup-cron}",
            zone = "Asia/Seoul"
    )
    public void cleanupUnverifiedAccounts() {

        log.info("이메일 미인증 Keycloak 계정 정리 작업 시작");

        Instant cutoff = Instant.now().minus(expiration);

        int deletedCount =
                keycloakAdminService.deleteExpiredUnverifiedUsers(cutoff);

        log.info(
                "이메일 미인증 Keycloak 계정 정리 완료. 삭제 계정 수: {}",
                deletedCount
        );
    }
}