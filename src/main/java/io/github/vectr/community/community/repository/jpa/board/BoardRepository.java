package io.github.vectr.community.community.repository.jpa.board;

import io.github.vectr.community.community.entity.board.Board;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BoardRepository extends JpaRepository<Board, Long> {
    // 삭제되지 않은 게시판이 존재하는지 확인
    boolean existsByIdAndDeletedAtIsNull(Long boardId);

    // 삭제된 게시판까지 포함해서 닉네임 중복 조회
    boolean existsByName(String name);

    // 삭제되지 않은 게시판 조회
    Optional<Board> findByIdAndDeletedAtIsNull(Long boardId);

    // 유효한 게시판 조회 및 비관적 쓰기 락 획득
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT b
    FROM Board b
    WHERE b.id = :boardId
      AND b.deletedAt IS NULL
    """)
    Optional<Board> findByIdAndDeletedAtIsNullForUpdate(
            @Param("boardId") Long boardId
    );

    // 게시판 즐겨찾기 수 증가
    @Modifying
    @Query("""
            UPDATE Board b
            SET b.favoriteCount = b.favoriteCount + 1
            WHERE b.id = :boardId
              AND b.deletedAt IS NULL
    """)
    int incrementFavoriteCount(@Param("boardId") Long boardId);

    // 게시판 즐겨찾기 수 감소
    @Modifying
    @Query("""
            UPDATE Board b
            SET b.favoriteCount = b.favoriteCount - 1
            WHERE b.id = :boardId
              AND b.favoriteCount > 0
    """)
    int decrementFavoriteCount(@Param("boardId") Long boardId);

    // 여러 게시판의 즐겨찾기 수 감소
    @Modifying
    @Query("""
    UPDATE Board b
    SET b.favoriteCount = b.favoriteCount - 1
    WHERE b.id IN :boardIds
      AND b.favoriteCount > 0
    """)
    int decrementFavoriteCounts(
            @Param("boardIds") List<Long> boardIds
    );
}
