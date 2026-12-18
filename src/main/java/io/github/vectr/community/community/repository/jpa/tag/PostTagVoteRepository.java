package io.github.vectr.community.community.repository.jpa.tag;

import io.github.vectr.community.community.entity.tag.PostTagVote;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PostTagVoteRepository extends JpaRepository<PostTagVote, Long> {

    // 기존 태그 투표 조회 및 비관적 쓰기 락 획득
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT ptv
        FROM PostTagVote ptv
        WHERE ptv.memberId = :memberId
          AND ptv.postTag.id = :postTagId
        """)
    Optional<PostTagVote> findVoteForUpdate(
            Long memberId,
            Long postTagId
    );
}
