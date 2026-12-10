package io.github.vectr.community.community.repository.jpa.board;

import io.github.vectr.community.community.entity.board.BoardManager;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BoardManagerRepository extends JpaRepository<BoardManager, Long> {
    // 회원 식별자로 게시판 관리자 권한 삭제
    void deleteAllByMemberId(Long memberId);

    // 특정 회원이 MANAGER 권한을 가지는지 확인
    boolean existsByMemberId(Long memberId);

    // 특정 회원이 특정 게시판에서 MANAGER 권한을 가지는지 확인
    boolean existsByMemberIdAndBoard_Id(Long memberId, Long boardId);

    // 특정 게시판의 모든 게시판 관리자 조회
    List<BoardManager> findAllByBoard_Id(Long boardId);
}
