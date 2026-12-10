package io.github.vectr.community.log.repository;

import io.github.vectr.community.log.entity.ActionLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActionLogRepository extends JpaRepository<ActionLog, Long> {

}
