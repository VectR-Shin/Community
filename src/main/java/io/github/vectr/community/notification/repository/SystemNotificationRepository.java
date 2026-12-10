package io.github.vectr.community.notification.repository;

import io.github.vectr.community.notification.entity.SystemNotification;
import io.github.vectr.community.notification.repository.queryDSL.SystemNotificationRepositoryCustom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface SystemNotificationRepository extends JpaRepository<SystemNotification, Integer>, SystemNotificationRepositoryCustom {


}
