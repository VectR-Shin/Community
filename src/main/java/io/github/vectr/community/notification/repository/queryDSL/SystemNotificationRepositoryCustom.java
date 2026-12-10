package io.github.vectr.community.notification.repository.queryDSL;

import io.github.vectr.community.notification.entity.SystemNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;

public interface SystemNotificationRepositoryCustom {

    Page<SystemNotification> search(
            Instant startAt,
            Instant endAt,
            List<Long> senderIds,
            Pageable pageable
    );
}