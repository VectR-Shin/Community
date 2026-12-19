package io.github.vectr.community.community.service.board;

import io.github.vectr.community.common.dto.CurrentSuspensionResponseDTO;
import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.community.api.board.BoardSuspensionQueryService;
import io.github.vectr.community.community.dto.board.BoardSuspensionResponseDTO;
import io.github.vectr.community.community.exception.BoardErrorCode;
import io.github.vectr.community.community.exception.BoardSuspensionErrorCode;
import io.github.vectr.community.community.repository.jpa.board.BoardMemberSuspensionRepository;
import io.github.vectr.community.community.repository.jpa.board.BoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class BoardSuspensionQueryServiceImpl implements BoardSuspensionQueryService {

    private final BoardRepository boardRepository;
    private final BoardMemberSuspensionRepository boardMemberSuspensionRepository;

    // 사용자에게 현재 적용 중인 특정 게시판 정지 정보 제공
    @Override
    @Transactional(readOnly = true)
    public CurrentSuspensionResponseDTO<BoardSuspensionResponseDTO> getCurrentBoardSuspension(Long memberId, Long boardId) {

        // 게시판 존재 여부 확인
        if (!boardRepository.existsByIdAndDeletedAtIsNull(boardId)) {
            throw new BusinessException(BoardErrorCode.BOARD_NOT_FOUND);
        }

        // 현재 적용 중인 게시판 정지 정보 조회
        BoardSuspensionResponseDTO boardSuspensionResponseDTO
                = boardMemberSuspensionRepository.findCurrentBoardSuspension(memberId, boardId, Instant.now())
                .orElse(null);

        return new CurrentSuspensionResponseDTO<>(boardSuspensionResponseDTO);
    }

    // 특정 게시판 활동 정지 여부 검증
    @Override
    @Transactional(readOnly = true)
    public void validateNotBanned(Long memberId, Long boardId) {
        if (boardMemberSuspensionRepository.existsCurrentBoardSuspension(
                memberId,
                boardId,
                Instant.now()
        )) {
            throw new BusinessException(
                    BoardSuspensionErrorCode.BOARD_MEMBER_BANNED
            );
        }
    }
}
