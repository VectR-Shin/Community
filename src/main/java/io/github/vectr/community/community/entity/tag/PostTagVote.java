package io.github.vectr.community.community.entity.tag;

import io.github.vectr.community.common.entity.BaseCreatedAtEntity;
import io.github.vectr.community.community.enums.TagVoteType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "post_tag_vote",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_post_tag_vote_member_post_tag",
                        columnNames = {"member_id", "post_tag_id"}
                )
        }
)
public class PostTagVote extends BaseCreatedAtEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_tag_id", nullable = false)
    private PostTag postTag;

    @Enumerated(EnumType.STRING)
    @Column(name = "vote_type", nullable = false, length = 20)
    private TagVoteType tagVoteType;

    public PostTagVote(
            Long memberId,
            PostTag postTag,
            TagVoteType tagVoteType
    ) {
        this.memberId = Objects.requireNonNull(memberId);
        this.postTag = Objects.requireNonNull(postTag);
        this.tagVoteType = Objects.requireNonNull(tagVoteType);
    }

    public void changeVoteType(TagVoteType tagVoteType) {
        this.tagVoteType = Objects.requireNonNull(tagVoteType);
    }
}