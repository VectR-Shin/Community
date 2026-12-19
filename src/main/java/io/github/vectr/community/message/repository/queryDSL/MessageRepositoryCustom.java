package io.github.vectr.community.message.repository.queryDSL;

import io.github.vectr.community.message.entity.Message;
import io.github.vectr.community.message.enums.MessageType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MessageRepositoryCustom {

    // 메시지 목록 조회 및 검색
    Page<Message> searchMessages(
            Long memberId,
            MessageType messageType,
            Boolean isRead,
            List<Long> counterpartIds,
            Pageable pageable
    );
}