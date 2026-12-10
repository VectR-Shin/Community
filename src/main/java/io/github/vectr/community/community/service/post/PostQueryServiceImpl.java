package io.github.vectr.community.community.service.post;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.community.api.post.PostQueryService;
import io.github.vectr.community.community.dto.post.PostSummaryResponseDTO;
import io.github.vectr.community.community.entity.post.Post;
import io.github.vectr.community.community.enums.PostType;
import io.github.vectr.community.community.repository.jpa.post.PostRepository;
import io.github.vectr.community.member.api.dto.user.UserSummaryResponseDTO;
import io.github.vectr.community.member.api.service.profile.ProfileQueryService;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostQueryServiceImpl implements PostQueryService {

    private final PostRepository postRepository;

    private final UserQueryService userQueryService;
    private final ProfileQueryService profileQueryService;

    // 프로필 공개 사용자의 게시글 목록 조회
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<PostSummaryResponseDTO> getPublicUserPosts(
            Long memberId,
            int page,
            int size
    ) {
        // 1. 프로필 공개 여부 확인
        profileQueryService.validateProfileExistsAndIsPublic(memberId);

        // 2. 사용자가 작성한 게시글 반환
        return getUserPosts(memberId, page, size);
    }

    // 사용자의 게시글 목록 조회
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<PostSummaryResponseDTO> getUserPosts(
            Long memberId,
            int page,
            int size
    ) {
        // 1. 페이징
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );

        // 2. 유효한 사용자 정보 조회
        UserSummaryResponseDTO userSummary =
                userQueryService.getActiveUserSummaryInfo(memberId);

        // 3. 게시글 조회 (게시판, 게시글 삭제 안 된 것만)
        Page<Post> posts = postRepository.findPostsByMemberIdAndPostType(
                memberId,
                PostType.POST,
                pageable
        );

        // 4. DTO 변환
        Page<PostSummaryResponseDTO> content = posts.map(post ->
                PostSummaryResponseDTO.from(
                        post,
                        userSummary.nickname(),
                        false
                )
        );

        // 5. 페이징 응답 생성
        return PageResponseDTO.from(content);
    }
}
