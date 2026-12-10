package io.github.vectr.community.community.entity.tag;

import io.github.vectr.community.community.entity.board.Board;
import io.github.vectr.community.community.entity.board.BoardCategory;
import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.enums.PostType;
import io.github.vectr.community.community.enums.TagVoteType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class PostTagVoteTest {

    @Nested
    @DisplayName("PostTagVote 생성")
    class Create {

        @Test
        @DisplayName("회원 ID, 게시글 태그, 투표 유형이 정상적으로 초기화된다.")
        void createWithAllFields() {
            // given
            Long memberId = 1L;
            PostTag postTag = createPostTag();
            TagVoteType tagVoteType = TagVoteType.RELEVANT;

            // when
            PostTagVote vote = new PostTagVote(
                    memberId,
                    postTag,
                    tagVoteType
            );

            // then
            assertThat(vote.getMemberId()).isEqualTo(memberId);
            assertThat(vote.getPostTag()).isEqualTo(postTag);
            assertThat(vote.getTagVoteType()).isEqualTo(tagVoteType);
        }
    }

    @Nested
    @DisplayName("PostTagVote 생성 실패")
    class CreateFailure {

        @Test
        @DisplayName("회원 ID가 null이면 예외가 발생한다.")
        void createWithNullMemberId() {
            // given
            PostTag postTag = createPostTag();

            // when & then
            assertThatNullPointerException()
                    .isThrownBy(() -> new PostTagVote(
                            null,
                            postTag,
                            TagVoteType.RELEVANT
                    ));
        }

        @Test
        @DisplayName("게시글 태그가 null이면 예외가 발생한다.")
        void createWithNullPostTag() {
            // when & then
            assertThatNullPointerException()
                    .isThrownBy(() -> new PostTagVote(
                            1L,
                            null,
                            TagVoteType.RELEVANT
                    ));
        }

        @Test
        @DisplayName("투표 유형이 null이면 예외가 발생한다.")
        void createWithNullVoteType() {
            // given
            PostTag postTag = createPostTag();

            // when & then
            assertThatNullPointerException()
                    .isThrownBy(() -> new PostTagVote(
                            1L,
                            postTag,
                            null
                    ));
        }
    }

    @Nested
    @DisplayName("PostTagVote 투표 유형 변경")
    class ChangeTagVoteType {

        @Test
        @DisplayName("RELEVANT에서 IRRELEVANT로 변경할 수 있다.")
        void changeRelevantToIrrelevant() {
            // given
            PostTagVote vote = createVote(TagVoteType.RELEVANT);

            // when
            vote.changeVoteType(TagVoteType.IRRELEVANT);

            // then
            assertThat(vote.getTagVoteType())
                    .isEqualTo(TagVoteType.IRRELEVANT);
        }

        @Test
        @DisplayName("IRRELEVANT에서 RELEVANT로 변경할 수 있다.")
        void changeIrrelevantToRelevant() {
            // given
            PostTagVote vote = createVote(TagVoteType.IRRELEVANT);

            // when
            vote.changeVoteType(TagVoteType.RELEVANT);

            // then
            assertThat(vote.getTagVoteType())
                    .isEqualTo(TagVoteType.RELEVANT);
        }

        @Test
        @DisplayName("동일한 투표 유형으로 변경할 수 있다.")
        void changeToSameVoteType() {
            // given
            PostTagVote vote = createVote(TagVoteType.RELEVANT);

            // when
            vote.changeVoteType(TagVoteType.RELEVANT);

            // then
            assertThat(vote.getTagVoteType())
                    .isEqualTo(TagVoteType.RELEVANT);
        }

        @Test
        @DisplayName("투표 유형을 null로 변경하면 예외가 발생한다.")
        void changeToNull() {
            // given
            PostTagVote vote = createVote(TagVoteType.RELEVANT);

            // when & then
            assertThatNullPointerException()
                    .isThrownBy(() -> vote.changeVoteType(null));
        }
    }

    private PostTagVote createVote(TagVoteType tagVoteType) {
        return new PostTagVote(
                1L,
                createPostTag(),
                tagVoteType
        );
    }

    private PostTag createPostTag() {
        return new PostTag(
                createPost(),
                createTag()
        );
    }

    private Post createPost() {
        return new Post(
                1L,
                createBoard(),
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