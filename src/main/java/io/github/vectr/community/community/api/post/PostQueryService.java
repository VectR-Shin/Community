package io.github.vectr.community.community.api.post;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.community.dto.post.PostResponseDTO;
import io.github.vectr.community.community.dto.post.PostSearchRequestDTO;
import io.github.vectr.community.community.dto.post.PostSummaryResponseDTO;

public interface PostQueryService {

    // 프로필 공개 사용자의 게시글 목록 조회
    PageResponseDTO<PostSummaryResponseDTO> getPublicUserPosts(
            Long memberId,
            int page, int size
    );

    // 사용자의 게시글 목록 조회
    PageResponseDTO<PostSummaryResponseDTO> getUserPosts(
            Long memberId,
            int page, int size
    );

    // 게시글 상세 조회
    PostResponseDTO getPost(Long memberId, Long postId, String uuid);

    // 게시글 목록 검색 및 조회
    PageResponseDTO<PostSummaryResponseDTO> getPosts(
            Long memberId,
            PostSearchRequestDTO postSearchRequestDTO,
            int page, int size
    );
}
