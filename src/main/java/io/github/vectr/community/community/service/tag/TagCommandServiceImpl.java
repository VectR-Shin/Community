package io.github.vectr.community.community.service.tag;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.common.exception.CommonErrorCode;
import io.github.vectr.community.common.util.ConstraintViolationUtils;
import io.github.vectr.community.community.api.tag.TagCommandService;
import io.github.vectr.community.community.dto.tag.TagCreateRequestDTO;
import io.github.vectr.community.community.dto.tag.TagResponseDTO;
import io.github.vectr.community.community.entity.board.Board;
import io.github.vectr.community.community.entity.tag.Tag;
import io.github.vectr.community.community.exception.BoardErrorCode;
import io.github.vectr.community.community.exception.TagErrorCode;
import io.github.vectr.community.community.repository.jpa.board.BoardManagerRepository;
import io.github.vectr.community.community.repository.jpa.board.BoardRepository;
import io.github.vectr.community.community.repository.jpa.tag.TagRepository;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TagCommandServiceImpl implements TagCommandService {
    @Value("${community.tag.max-count}")
    private long tagMaxCount;

    private final BoardRepository boardRepository;
    private final BoardManagerRepository boardManagerRepository;
    private final TagRepository tagRepository;

    private final LogCommandService logCommandService;

    // 게시판에 신규 태그 등록
    @Override
    @Transactional
    public TagResponseDTO createTag(Long memberId, Long boardId, TagCreateRequestDTO tagCreateRequestDTO) {
        // 1. 유효한 게시판 조회 및 비관적 쓰기 락 획득
        Board board = boardRepository.findByIdAndDeletedAtIsNullForUpdate(boardId)
                .orElseThrow(() ->
                        new BusinessException(BoardErrorCode.BOARD_NOT_FOUND)
                );

        // 2. 회원이 해당 게시판의 MANAGER 인지 검증
        if (!boardManagerRepository.existsByMemberIdAndBoard_Id(memberId, boardId)) {
            throw new BusinessException(CommonErrorCode.ACCESS_DENIED);
        }

        // 3. 태그 등록 제한 확인
        if (tagRepository.hasAtLeastCountByBoardId(boardId, tagMaxCount)) {
            throw new BusinessException(
                    TagErrorCode.TAG_LIMIT_EXCEEDED,
                    "태그는 게시판 당 최대 " + tagMaxCount + "개 까지 등록 가능합니다."
            );
        }

        // 4. 태그 명 중복 확인
        if (tagRepository.existsByBoard_IdAndName(boardId, tagCreateRequestDTO.name())) {
            throw new BusinessException(TagErrorCode.DUPLICATE_TAG_NAME);
        }

        // 5. 태그 등록
        Tag tag = new Tag(board, tagCreateRequestDTO.name());

        try {
            tag = tagRepository.saveAndFlush(tag);
        } catch (DataIntegrityViolationException e) {
            if (ConstraintViolationUtils.isConstraintViolation(
                    e, "uq_tag_board_name"
            )) {
                throw new BusinessException(
                        TagErrorCode.DUPLICATE_TAG_NAME
                );
            }

            throw e;
        }

        // 6. 로그 생성
        logCommandService.createLog(
                memberId,
                LogActorRole.MANAGER,
                boardId,
                tag.getId(),
                LogTargetType.TAG,
                LogActionType.CREATE,
                "태그 등록"
        );

        // 7. TagResponseDTO 생성 및 반환
        return TagResponseDTO.from(tag);
    }
}
