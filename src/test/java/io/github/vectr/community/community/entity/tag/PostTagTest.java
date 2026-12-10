package io.github.vectr.community.community.entity.tag;

import io.github.vectr.community.community.entity.board.Board;
import io.github.vectr.community.community.entity.board.BoardCategory;
import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.enums.PostType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class PostTagTest {

    @Nested
    @DisplayName("PostTag 생성")
    class Create {

        @Test
        @DisplayName("게시글과 태그가 정상적으로 초기화된다.")
        void createWithAllFields() {
            // given
            Post post = createPost();
            Tag tag = createTag();

            // when
            PostTag postTag = new PostTag(post, tag);

            // then
            assertThat(postTag.getPost()).isEqualTo(post);
            assertThat(postTag.getTag()).isEqualTo(tag);
            assertThat(postTag.getDeletedAt()).isNull();
            assertThat(postTag.isDeleted()).isFalse();
        }
    }

    @Nested
    @DisplayName("PostTag 생성 실패")
    class CreateFailure {

        @Test
        @DisplayName("게시글이 null이면 예외가 발생한다.")
        void createWithNullPost() {
            // given
            Tag tag = createTag();

            // when & then
            assertThatNullPointerException()
                    .isThrownBy(() -> new PostTag(null, tag));
        }

        @Test
        @DisplayName("태그가 null이면 예외가 발생한다.")
        void createWithNullTag() {
            // given
            Post post = createPost();

            // when & then
            assertThatNullPointerException()
                    .isThrownBy(() -> new PostTag(post, null));
        }
    }

    @Nested
    @DisplayName("PostTag 삭제")
    class Delete {

        @Test
        @DisplayName("삭제하면 deletedAt이 설정되고 삭제 상태가 된다.")
        void delete() {
            // given
            PostTag postTag = createPostTag();

            // when
            postTag.delete();

            // then
            assertThat(postTag.getDeletedAt()).isNotNull();
            assertThat(postTag.isDeleted()).isTrue();
        }

        @Test
        @DisplayName("반복 삭제해도 삭제 상태가 유지된다.")
        void deleteAgain() {
            // given
            PostTag postTag = createPostTag();
            postTag.delete();

            // when
            postTag.delete();

            // then
            assertThat(postTag.getDeletedAt()).isNotNull();
            assertThat(postTag.isDeleted()).isTrue();
        }
    }

    @Nested
    @DisplayName("PostTag 복구")
    class Restore {

        @Test
        @DisplayName("삭제된 PostTag를 복구하면 deletedAt이 null이 된다.")
        void restore() {
            // given
            PostTag postTag = createPostTag();
            postTag.delete();

            // when
            postTag.restore();

            // then
            assertThat(postTag.getDeletedAt()).isNull();
            assertThat(postTag.isDeleted()).isFalse();
        }

        @Test
        @DisplayName("삭제되지 않은 PostTag를 복구해도 활성 상태가 유지된다.")
        void restoreWithoutDelete() {
            // given
            PostTag postTag = createPostTag();

            // when
            postTag.restore();

            // then
            assertThat(postTag.getDeletedAt()).isNull();
            assertThat(postTag.isDeleted()).isFalse();
        }
    }

    private PostTag createPostTag() {
        return new PostTag(createPost(), createTag());
    }

    private Post createPost() {
        Board board = createBoard();

        return new Post(
                1L,
                board,
                "테스트 게시글",
                "테스트 게시글 내용입니다.",
                PostType.POST
        );
    }

    private Tag createTag() {
        return new Tag(createBoard(), "Java");
    }

    private Board createBoard() {
        BoardCategory category = new BoardCategory("일반");

        return new Board(
                category,
                "자유게시판",
                "자유롭게 이야기를 나누는 게시판"
        );
    }
}