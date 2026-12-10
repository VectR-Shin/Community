CREATE TABLE action_log (
    id BIGINT NOT NULL AUTO_INCREMENT,
    actor_id BIGINT NOT NULL,
    actor_role VARCHAR(20) NOT NULL,
    board_id BIGINT NULL,
    target_id BIGINT NULL,
    target_type VARCHAR(30) NOT NULL,
    action_type VARCHAR(30) NOT NULL,
    message VARCHAR(100) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_action_log PRIMARY KEY (id),

    CONSTRAINT chk_action_log_actor_role CHECK (actor_role IN ('ADMIN', 'MANAGER', 'USER'))
);