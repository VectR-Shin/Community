package io.github.vectr.community.community.entity.tag;

import io.github.vectr.community.community.entity.board.Board;
import io.github.vectr.community.community.entity.board.BoardCategory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class TagTest {

    @Nested
    @DisplayName("Tag 생성")
    class Create {

        @Test
        @DisplayName("게시판과 태그 이름이 정상적으로 초기화된다.")
        void createWithAllFields() {
            // given
            BoardCategory category = new BoardCategory("일반");
            Board board = new Board(
                    category,
                    "자유게시판",
                    "자유롭게 이야기를 나누는 게시판"
            );
            String name = "Java";

            // when
            Tag tag = new Tag(board, name);

            // then
            assertThat(tag.getBoard()).isEqualTo(board);
            assertThat(tag.getName()).isEqualTo(name);
        }

        @Test
        @DisplayName("공백이 포함된 태그 이름도 생성할 수 있다.")
        void createWithWhitespaceName() {
            // given
            BoardCategory category = new BoardCategory("일반");
            Board board = new Board(
                    category,
                    "자유게시판",
                    "자유롭게 이야기를 나누는 게시판"
            );
            String name = "Spring Boot";

            // when
            Tag tag = new Tag(board, name);

            // then
            assertThat(tag.getBoard()).isEqualTo(board);
            assertThat(tag.getName()).isEqualTo(name);
        }
    }

    @Nested
    @DisplayName("Tag 생성 실패")
    class CreateFailure {

        @Test
        @DisplayName("게시판이 null이면 예외가 발생한다.")
        void createWithNullBoard() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new Tag(null, "Java"));
        }

        @Test
        @DisplayName("태그 이름이 null이면 예외가 발생한다.")
        void createWithNullName() {
            // given
            BoardCategory category = new BoardCategory("일반");
            Board board = new Board(
                    category,
                    "자유게시판",
                    "자유롭게 이야기를 나누는 게시판"
            );

            // when & then
            assertThatNullPointerException()
                    .isThrownBy(() -> new Tag(board, null));
        }
    }
}