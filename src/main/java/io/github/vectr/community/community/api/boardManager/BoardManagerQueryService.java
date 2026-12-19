package io.github.vectr.community.community.api.boardManager;

import java.util.Optional;

public interface BoardManagerQueryService {

    // MANAGER 권한 보유 여부 확인
    boolean isManager(Long memberId);

    // 관리 중인 게시판 ID 조회
    Optional<Long> findManagedBoardId(Long memberId);
}