package io.github.vectr.community.community.repository.jpa.tag;

import io.github.vectr.community.community.entity.tag.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface TagRepository extends JpaRepository<Tag, Long> {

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

    // 특정 게시판에 속한 태그 리스트 조회
    List<Tag> findAllByBoard_IdAndIdIn(Long boardId, Collection<Long> tagIds);

    // 특정 게시판에 속한 태그가 리스트에서 몇 개인지 조회
    long countByBoard_IdAndIdIn(Long boardId, Collection<Long> tagIds);
}
