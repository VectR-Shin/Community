package io.github.vectr.community.community.service.tag;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.community.api.tag.TagQueryService;
import io.github.vectr.community.community.dto.tag.TagSummaryResponseDTO;
import io.github.vectr.community.community.exception.BoardErrorCode;
import io.github.vectr.community.community.repository.jpa.board.BoardRepository;
import io.github.vectr.community.community.repository.jpa.tag.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagQueryServiceImpl implements TagQueryService {

    private final BoardRepository boardRepository;
    private final TagRepository tagRepository;

    // 게시판 태그 전체 목록 조회
    @Override
    @Transactional(readOnly = true)
    public List<TagSummaryResponseDTO> getTags(Long boardId) {

        // 게시판 유효성 확인
        if (!boardRepository.existsByIdAndDeletedAtIsNull(boardId)) {
            throw new BusinessException(
                    BoardErrorCode.BOARD_NOT_FOUND
            );
        }

        // 게시판 태그 목록 조회 및 DTO 변환
        return tagRepository
                .findAllByBoard_IdOrderByNameAsc(boardId)
                .stream()
                .map(TagSummaryResponseDTO::from)
                .toList();
    }
}