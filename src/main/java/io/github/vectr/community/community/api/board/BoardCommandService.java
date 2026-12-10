package io.github.vectr.community.community.api.board;

import io.github.vectr.community.community.dto.board.BoardCreateRequestDTO;
import io.github.vectr.community.community.dto.board.BoardResponseDTO;

public interface BoardCommandService {

    // 게시판 생성
    BoardResponseDTO createBoard(Long memberId, BoardCreateRequestDTO boardCreateRequestDTO);
}
