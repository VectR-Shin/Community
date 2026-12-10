package io.github.vectr.community.community.service.notice;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.common.exception.CommonErrorCode;
import io.github.vectr.community.community.api.notice.NoticeCommandService;
import io.github.vectr.community.community.dto.notice.NoticeCreateRequestDTO;
import io.github.vectr.community.community.dto.notice.NoticeResponseDTO;
import io.github.vectr.community.community.entity.board.Board;
import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.enums.PostType;
import io.github.vectr.community.community.exception.BoardErrorCode;
import io.github.vectr.community.community.repository.jpa.board.BoardFavoriteRepository;
import io.github.vectr.community.community.repository.jpa.board.BoardManagerRepository;
import io.github.vectr.community.community.repository.jpa.board.BoardRepository;
import io.github.vectr.community.community.repository.jpa.post.PostRepository;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import io.github.vectr.community.member.api.dto.user.UserSummaryResponseDTO;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import io.github.vectr.community.notification.api.NotificationCommandService;
import io.github.vectr.community.notification.dto.NotificationCreateRequestDTO;
import io.github.vectr.community.notification.enums.NotificationActionType;
import io.github.vectr.community.notification.enums.NotificationTargetType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NoticeCommandServiceImpl implements NoticeCommandService {

    private final BoardRepository boardRepository;
    private final BoardManagerRepository boardManagerRepository;
    private final BoardFavoriteRepository boardFavoriteRepository;
    private final PostRepository postRepository;

    private final UserQueryService userQueryService;
    private final LogCommandService logCommandService;
    private final NotificationCommandService notificationCommandService;

    // 게시판 공지글 생성
    @Override
    @Transactional
    public NoticeResponseDTO createNotice(
            Long memberId,
            Long boardId,
            NoticeCreateRequestDTO noticeCreateRequestDTO
    ) {
        // 1. 유효한 게시판 조회
        Board board = boardRepository.findByIdAndDeletedAtIsNull(boardId)
                .orElseThrow(() ->
                        new BusinessException(BoardErrorCode.BOARD_NOT_FOUND)
                );

        // 2. 유효한 사용자 조회
        UserSummaryResponseDTO validUserSummaryInfo = userQueryService.getActiveUserSummaryInfo(memberId);

        // 3. 사용자의 현재 게시판 관리자(MANAGER) 권한 확인
        if (!boardManagerRepository.existsByMemberIdAndBoard_Id(memberId, boardId)) {
            throw new BusinessException(CommonErrorCode.ACCESS_DENIED);
        }

        // 4. 공지글 생성 및 저장
        Post notice = new Post(
                validUserSummaryInfo.memberId(),
                board,
                noticeCreateRequestDTO.title(),
                noticeCreateRequestDTO.content(),
                PostType.NOTICE
        );

        notice = postRepository.save(notice);

        // 5. 로그 생성
        logCommandService.createLog(
                validUserSummaryInfo.memberId(),
                LogActorRole.MANAGER,
                board.getId(),
                notice.getId(),
                LogTargetType.BOARD_NOTICE,
                LogActionType.CREATE,
                "게시판 공지글 생성"
        );

        // 6. 알림 수신 대상 조회
        List<Long> receiverIds =
                boardFavoriteRepository.findAllMemberIdsByBoardIdExcludingMember(boardId, memberId);

        // 7. 게시판 공지글 생성 알림 발송
        notificationCommandService.createBulkNotifications(
                receiverIds,
                new NotificationCreateRequestDTO(
                        boardId,
                        NotificationActionType.CREATE,
                        "즐겨찾기한 게시판에 새로운 공지글이 등록되었습니다.",
                        NotificationTargetType.BOARD_NOTICE,
                        notice.getId()
                )
        );

        // 8. NoticeResponseDTO 생성 및 반환
        return NoticeResponseDTO.from(
                notice,
                validUserSummaryInfo.nickname(),
                false
        );
    }
}
