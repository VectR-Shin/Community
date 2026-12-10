package io.github.vectr.community.community.service.post;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.community.api.post.PostCommandService;
import io.github.vectr.community.community.dto.post.PostCreateRequestDTO;
import io.github.vectr.community.community.dto.post.PostResponseDTO;
import io.github.vectr.community.community.dto.tag.PostTagResponseDTO;
import io.github.vectr.community.community.entity.board.Board;
import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.entity.tag.PostTag;
import io.github.vectr.community.community.entity.tag.Tag;
import io.github.vectr.community.community.enums.BoardStatus;
import io.github.vectr.community.community.enums.PostType;
import io.github.vectr.community.community.exception.BoardErrorCode;
import io.github.vectr.community.community.exception.BoardSuspensionErrorCode;
import io.github.vectr.community.community.exception.TagErrorCode;
import io.github.vectr.community.community.repository.jpa.board.BoardMemberSuspensionRepository;
import io.github.vectr.community.community.repository.jpa.board.BoardRepository;
import io.github.vectr.community.community.repository.jpa.post.PostRepository;
import io.github.vectr.community.community.repository.jpa.tag.PostTagRepository;
import io.github.vectr.community.community.repository.jpa.tag.TagRepository;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import io.github.vectr.community.member.api.dto.user.UserSummaryResponseDTO;
import io.github.vectr.community.member.api.service.suspension.SuspensionQueryService;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostCommandServiceImpl implements PostCommandService {

    private final BoardRepository boardRepository;
    private final BoardMemberSuspensionRepository boardMemberSuspensionRepository;
    private final TagRepository tagRepository;
    private final PostRepository postRepository;
    private final PostTagRepository postTagRepository;

    private final UserQueryService userQueryService;
    private final SuspensionQueryService suspensionQueryService;
    private final LogCommandService logCommandService;

    // 게시글 생성
    @Override
    @Transactional
    public PostResponseDTO createPost(
            Long memberId,
            PostCreateRequestDTO postCreateRequestDTO
    ) {

        // 1. 유효한 사용자 정보 조회
        UserSummaryResponseDTO validUserSummaryInfo
                = userQueryService.getActiveUserSummaryInfo(memberId);

        // 2. 전역 정지 여부 확인
        suspensionQueryService.validateNotBanned(validUserSummaryInfo.memberId());

        // 3. 유효한 게시판 정보 조회
        Board board
                = boardRepository.findByIdAndDeletedAtIsNull(postCreateRequestDTO.boardId())
                .orElseThrow(() ->
                        new BusinessException(BoardErrorCode.BOARD_NOT_FOUND)
                );

        // 4. 게시판 상태 확인
        if (board.getBoardStatus() != BoardStatus.NORMAL) {
            throw new BusinessException(BoardErrorCode.BOARD_READ_ONLY);
        }

        // 5. 게시판 정지 여부 확인
        if (boardMemberSuspensionRepository
                .existsCurrentBoardSuspension(
                        validUserSummaryInfo.memberId(),
                        board.getId(),
                        Instant.now())
        ) {
            throw new BusinessException(BoardSuspensionErrorCode.BOARD_MEMBER_BANNED);
        }

        // 6. 태그 검증
        List<Tag> tags = validateTags(
                board.getId(),
                postCreateRequestDTO.tagIds()
        );

        // 7. 게시글 생성 및 저장
        Post post = new Post(
                validUserSummaryInfo.memberId(),
                board,
                postCreateRequestDTO.title(),
                postCreateRequestDTO.content(),
                PostType.POST
        );

        Post savedPost = postRepository.save(post);

        // 8. 게시글-태그 관계 생성 및 저장
        List<PostTag> postTags
                = tags
                .stream()
                .map(tag -> new PostTag(savedPost, tag))
                .toList();

        postTagRepository.saveAll(postTags);

        // 9. 로그 생성
        logCommandService.createLog(
                validUserSummaryInfo.memberId(),
                LogActorRole.USER,
                board.getId(),
                savedPost.getId(),
                LogTargetType.POST,
                LogActionType.CREATE,
                "게시글 생성"
        );

        // 10. PostResponseDTO 생성 및 반환
        List<PostTagResponseDTO> tagResponses = tags.stream()
                .map(tag -> PostTagResponseDTO.from(
                        tag,
                        0L,
                        0L,
                        null
                ))
                .toList();

        return PostResponseDTO.from(
                savedPost,
                validUserSummaryInfo.nickname(),
                false, // authorWithdrawn
                null,  // myReaction
                tagResponses
        );
    }

    // 태그 검증 및 조회
    private List<Tag> validateTags(Long boardId, List<Long> tagIds) {

        // 태그가 없는 경우
        if (tagIds.isEmpty()) {
            return List.of();
        }

        // 중복 태그 확인
        if (tagIds.size() != tagIds.stream().distinct().count()) {
            throw new BusinessException(TagErrorCode.CANNOT_USE_SAME_TAG);
        }

        // 해당 게시판에 속한 태그 조회
        List<Tag> tags = tagRepository.findAllByBoard_IdAndIdIn(boardId, tagIds);

        // 존재하지 않거나 해당 게시판에 속하지 않은 태그 확인
        if (tags.size() != tagIds.size()) {
            throw new BusinessException(TagErrorCode.TAG_NOT_FOUND);
        }

        return tags;
    }
}
