package io.github.vectr.community.community.entity.tag;

import io.github.vectr.community.common.entity.BaseCreatedAtEntity;
import io.github.vectr.community.community.entity.board.Board;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "tag",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_tag_board_name",
                        columnNames = {"board_id", "name"}
                )
        }
)
public class Tag extends BaseCreatedAtEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "board_id", nullable = false)
    private Board board;

    @Column(nullable = false, length = 20)
    private String name;

    public Tag(Board board, String name) {
        this.board = Objects.requireNonNull(board);
        this.name = Objects.requireNonNull(name);
    }
}