package io.github.vectr.community.community.entity.tag;

import io.github.vectr.community.common.entity.BaseCreatedAtEntity;
import io.github.vectr.community.community.entity.post.Post;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Objects;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "post_tag",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_post_tag_post_tag",
                        columnNames = {"post_id", "tag_id"}
                )
        }
)
public class PostTag extends BaseCreatedAtEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "post_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_post_tag_post")
    )
    private Post post;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "tag_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_post_tag_tag")
    )
    private Tag tag;

    @Column(name = "relevant_count", nullable = false)
    private long relevantCount = 0L;

    @Column(name = "irrelevant_count", nullable = false)
    private long irrelevantCount = 0L;

    @Column(name = "is_searchable", nullable = false)
    private boolean searchable = true;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    public PostTag(Post post, Tag tag) {
        this.post = Objects.requireNonNull(post);
        this.tag = Objects.requireNonNull(tag);
    }

    public void incrementRelevantCount() {
        this.relevantCount++;
    }

    public void decrementRelevantCount() {
        this.relevantCount--;
    }

    public void incrementIrrelevantCount() {
        this.irrelevantCount++;
    }

    public void decrementIrrelevantCount() {
        this.irrelevantCount--;
    }

    public void changeSearchable(boolean searchable) {
        this.searchable = searchable;
    }

    public void delete() {
        this.deletedAt = Instant.now();
    }

    public void restore() {
        this.deletedAt = null;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }
}