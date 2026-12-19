package io.github.vectr.community.community.service.notice;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.community.api.notice.NoticeQueryService;
import io.github.vectr.community.community.api.post.PostViewCommandService;
import io.github.vectr.community.community.dto.notice.NoticeResponseDTO;
import io.github.vectr.community.community.dto.notice.NoticeSearchRequestDTO;
import io.github.vectr.community.community.dto.notice.NoticeSummaryProjection;
import io.github.vectr.community.community.dto.notice.NoticeSummaryResponseDTO;
import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.enums.PostKeywordType;
import io.github.vectr.community.community.enums.PostType;
import io.github.vectr.community.community.exception.BoardErrorCode;
import io.github.vectr.community.community.exception.NoticeErrorCode;
import io.github.vectr.community.community.repository.jpa.board.BoardRepository;
import io.github.vectr.community.community.repository.jpa.post.PostRepository;
import io.github.vectr.community.member.api.dto.user.AuthorInfoDTO;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoticeQueryServiceImpl implements NoticeQueryService {

    private final PostRepository postRepository;
    private final BoardRepository boardRepository;
    private final UserQueryService userQueryService;

    private final PostViewCommandService postViewCommandService;

    // 게시판 공지글 목록 조회 및 검색
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<NoticeSummaryResponseDTO> getNotices(
            NoticeSearchRequestDTO requestDTO,
            int page,
            int size
    ) {
        // 검색어 정규화
        String keyword = requestDTO.keyword() == null
                ? null
                : requestDTO.keyword().strip();

        // 검색 대상 기본값 설정
        PostKeywordType keywordType = requestDTO.keywordType() == null
                ? PostKeywordType.TITLE_CONTENT
                : requestDTO.keywordType();

        Long boardId = requestDTO.boardId();

        // 게시판 유효성 확인
        if (boardId != null
                && !boardRepository.existsByIdAndDeletedAtIsNull(boardId)) {
            throw new BusinessException(BoardErrorCode.BOARD_NOT_FOUND);
        }

        // 페이지네이션 설정
        Pageable pageable = PageRequest.of(page, size);

        // 게시판 공지글 목록 조회
        Page<NoticeSummaryProjection> noticePage =
                postRepository.searchNotices(
                        keyword,
                        keywordType,
                        boardId,
                        pageable
                );

        // 작성자 식별자 목록 추출
        List<Long> authorIds = noticePage.getContent()
                .stream()
                .map(NoticeSummaryProjection::authorId)
                .distinct()
                .toList();

        // 작성자 정보 일괄 조회
        Map<Long, AuthorInfoDTO> authorInfoMap =
                userQueryService.getAuthorInfoList(authorIds)
                        .stream()
                        .collect(Collectors.toMap(
                                AuthorInfoDTO::memberId,
                                Function.identity()
                        ));

        // 응답 DTO 변환
        Page<NoticeSummaryResponseDTO> responsePage =
                noticePage.map(notice -> {
                    AuthorInfoDTO authorInfo =
                            authorInfoMap.get(notice.authorId());

                    return NoticeSummaryResponseDTO.from(
                            notice,
                            authorInfo.withdrawn()
                                    ? null
                                    : authorInfo.nickname(),
                            authorInfo.withdrawn()
                    );
                });

        return PageResponseDTO.from(responsePage);
    }

    // 게시판 공지글 상세 조회
    @Override
    @Transactional
    public NoticeResponseDTO getNotice(
            Long noticeId,
            String uuid
    ) {
        // 유효한 게시판 공지글 조회
        Post notice = findValidNotice(noticeId);

        // 조회수 집계
        boolean viewCounted =
                postViewCommandService.countView(noticeId, uuid);

        // 조회수가 증가한 경우 공지글 재조회
        if (viewCounted) {
            notice = findValidNotice(noticeId);
        }

        // 작성자 정보 조회
        AuthorInfoDTO authorInfo =
                userQueryService.getAuthorInfo(notice.getMemberId());

        // 응답 DTO 생성
        return NoticeResponseDTO.from(
                notice,
                authorInfo.withdrawn()
                        ? null
                        : authorInfo.nickname(),
                authorInfo.withdrawn()
        );
    }

    // 유효한 게시판 공지글 조회
    private Post findValidNotice(Long noticeId) {
        Post notice = postRepository
                .findByIdAndPostTypeAndDeletedAtIsNull(
                        noticeId,
                        PostType.NOTICE
                )
                .orElseThrow(() ->
                        new BusinessException(
                                NoticeErrorCode.NOTICE_NOT_FOUND
                        )
                );

        // 게시판 유효성 확인
        if (notice.getBoard().getDeletedAt() != null) {
            throw new BusinessException(
                    BoardErrorCode.BOARD_NOT_FOUND
            );
        }

        return notice;
    }
}