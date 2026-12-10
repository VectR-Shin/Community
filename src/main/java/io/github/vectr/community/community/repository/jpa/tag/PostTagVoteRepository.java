package io.github.vectr.community.community.repository.jpa.tag;

import io.github.vectr.community.community.entity.tag.PostTagVote;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostTagVoteRepository extends JpaRepository<PostTagVote, Long> {
}
