package io.github.vectr.community.community.service.board;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.common.util.ConstraintViolationUtils;
import io.github.vectr.community.community.api.board.BoardCommandService;
import io.github.vectr.community.community.dto.board.BoardCreateRequestDTO;
import io.github.vectr.community.community.dto.board.BoardResponseDTO;
import io.github.vectr.community.community.entity.board.Board;
import io.github.vectr.community.community.entity.board.BoardCategory;
import io.github.vectr.community.community.entity.board.BoardManager;
import io.github.vectr.community.community.exception.BoardCategoryErrorCode;
import io.github.vectr.community.community.exception.BoardErrorCode;
import io.github.vectr.community.community.exception.BoardManagerErrorCode;
import io.github.vectr.community.community.repository.jpa.category.BoardCategoryRepository;
import io.github.vectr.community.community.repository.jpa.board.BoardManagerRepository;
import io.github.vectr.community.community.repository.jpa.board.BoardRepository;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import io.github.vectr.community.member.api.service.suspension.SuspensionQueryService;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import io.github.vectr.community.member.api.dto.user.UserSummaryResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardCommandServiceImpl implements BoardCommandService {

    private final BoardRepository boardRepository;
    private final BoardManagerRepository boardManagerRepository;
    private final BoardCategoryRepository boardCategoryRepository;

    private final UserQueryService userQueryService;
    private final SuspensionQueryService suspensionQueryService;
    private final LogCommandService logCommandService;

    // 게시판 생성
    @Override
    @Transactional
    public BoardResponseDTO createBoard(Long memberId, BoardCreateRequestDTO boardCreateRequestDTO) {
        // 1. 유효한 회원 정보 조회
        UserSummaryResponseDTO userSummaryResponseDTO
                = userQueryService.getActiveUserSummaryInfo(memberId);

        // 2. 회원의 전역 활동 제한 유무 확인
        suspensionQueryService.validateNotBanned(memberId);

        // 3. 다른 게시판에서 MANAGER 권한 가지는지 확인
        if (boardManagerRepository.existsByMemberId(memberId)) {
            throw new BusinessException(BoardManagerErrorCode.ALREADY_BOARD_MANAGER);
        }

        // 4. 카테고리 존재 여부 확인 및 조회
        BoardCategory category
                = boardCategoryRepository.findById(boardCreateRequestDTO.categoryId())
                .orElseThrow(() -> new BusinessException(BoardCategoryErrorCode.CATEGORY_NOT_FOUND));

        // 5. 게시판명 중복 확인
        if (boardRepository.existsByName(boardCreateRequestDTO.name())) {
            throw new BusinessException(BoardErrorCode.DUPLICATE_BOARD_NAME);
        }

        // 6. 게시판 생성
        Board board = new Board(
                category,
                boardCreateRequestDTO.name(),
                boardCreateRequestDTO.description()
        );

        try {
            board = boardRepository.saveAndFlush(board);
        } catch (DataIntegrityViolationException e) {
            if (ConstraintViolationUtils.isConstraintViolation(
                    e, "uq_board_name"
            )) {
                throw new BusinessException(
                        BoardErrorCode.DUPLICATE_BOARD_NAME
                );
            }

            throw e;
        }

        // 7. 생성자를 MANAGER 지정
        BoardManager boardManager = new BoardManager(board, memberId);

        try {
            boardManagerRepository.saveAndFlush(boardManager);
        } catch (DataIntegrityViolationException e) {
            if (ConstraintViolationUtils.isConstraintViolation(
                    e, "uq_board_manager_member"
            )) {
                throw new BusinessException(
                        BoardManagerErrorCode.ALREADY_BOARD_MANAGER
                );
            }

            throw e;
        }

        // 8. 로그 생성
        logCommandService.createLog(
                memberId,
                LogActorRole.USER,
                board.getId(),
                board.getId(),
                LogTargetType.BOARD,
                LogActionType.CREATE,
                "게시판 생성"
        );

        // 9. BoardResponseDTO 생성 및 반환
        return BoardResponseDTO.from(
                board,
                false,
                List.of(userSummaryResponseDTO)
        );
    }
}
