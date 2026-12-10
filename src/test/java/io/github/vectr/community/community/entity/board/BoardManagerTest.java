package io.github.vectr.community.community.entity.board;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BoardManagerTest {

    private Board createDefaultBoard() {
        return new Board(
                new BoardCategory("자유게시판"),
                "테스트 게시판",
                "테스트 설명"
        );
    }

    private BoardManager createDefaultBoardManager() {
        return new BoardManager(
                createDefaultBoard(),
                1L
        );
    }

    @Test
    @DisplayName("BoardManager 객체를 정상적으로 생성한다.")
    void createBoardManager() {
        // given
        Board board = createDefaultBoard();
        Long memberId = 1L;

        // when
        BoardManager manager = new BoardManager(board, memberId);

        // then
        assertThat(manager.getBoard()).isEqualTo(board);
        assertThat(manager.getMemberId()).isEqualTo(memberId);
    }

    @Test
    @DisplayName("Board가 null이면 예외가 발생한다.")
    void createBoardManagerWithNullBoard() {
        assertThatThrownBy(() ->
                new BoardManager(null, 1L)
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("MemberId가 null이면 예외가 발생한다.")
    void createBoardManagerWithNullMemberId() {
        assertThatThrownBy(() ->
                new BoardManager(
                        createDefaultBoard(),
                        null
                )
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Role이 null이면 예외가 발생한다.")
    void createBoardManagerWithNullRole() {
        assertThatThrownBy(() ->
                new BoardManager(
                        createDefaultBoard(),
                        1L
                )
        ).isInstanceOf(NullPointerException.class);
    }
}