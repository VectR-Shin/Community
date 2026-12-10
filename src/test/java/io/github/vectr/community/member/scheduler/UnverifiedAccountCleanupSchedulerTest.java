package io.github.vectr.community.member.scheduler;

import io.github.vectr.community.config.security.oauth2.keycloak.KeycloakAdminService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UnverifiedAccountCleanupSchedulerTest {

    @Mock
    private KeycloakAdminService keycloakAdminService;

    @InjectMocks
    private UnverifiedAccountCleanupScheduler scheduler;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(
                scheduler,
                "expiration",
                Duration.ofHours(24)
        );
    }

    @Test
    @DisplayName("이메일 미인증 Keycloak 계정 정리 서비스를 호출한다.")
    void cleanupUnverifiedAccounts() {
        // given
        when(keycloakAdminService.deleteExpiredUnverifiedUsers(
                any(Instant.class)
        )).thenReturn(0);

        // when
        scheduler.cleanupUnverifiedAccounts();

        // then
        verify(keycloakAdminService)
                .deleteExpiredUnverifiedUsers(any(Instant.class));
    }
}
