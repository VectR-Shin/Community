package io.github.vectr.community.community.repository.jpa.tag;

import io.github.vectr.community.community.entity.tag.Tag;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {

    // 유효한 게시판 태그 조회 및 비관적 읽기 락 획득
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("""
    SELECT t
    FROM Tag t
    WHERE t.id = :tagId
      AND t.board.id = :boardId
    """)
    Optional<Tag> findByIdAndBoardIdForShare(
            Long tagId,
            Long boardId
    );

    // 특정 게시판의 태그 개수가 지정된 개수 이상인지 확인
    @Query("""
        SELECT CASE WHEN COUNT(t) >= :count THEN true ELSE false END
        FROM Tag t
        WHERE t.board.id = :boardId
        """)
    boolean hasAtLeastCountByBoardId(
            @Param("boardId") Long boardId,
            @Param("count") long count
    );

    // 게시판에 이미 등록한 태그 명인지 확인
    boolean existsByBoard_IdAndName(Long boardId, String name);

    // tagIds 중에서 특정 게시판에 속한 태그 리스트 조회
    List<Tag> findAllByBoard_IdAndIdIn(Long boardId, Collection<Long> tagIds);

    // 특정 게시판에 등록된 전체 태그 태그명 오름차순 조회
    List<Tag> findAllByBoard_IdOrderByNameAsc(Long boardId);

    // 특정 게시판에 속한 태그가 리스트에서 몇 개인지 조회
    long countByBoard_IdAndIdIn(Long boardId, Collection<Long> tagIds);
}
