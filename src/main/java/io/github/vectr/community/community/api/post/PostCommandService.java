package io.github.vectr.community.community.api.post;

import io.github.vectr.community.community.dto.post.PostCreateRequestDTO;
import io.github.vectr.community.community.dto.post.PostResponseDTO;
import io.github.vectr.community.community.dto.post.PostUpdateRequestDTO;

public interface PostCommandService {

    // 게시글 생성
    PostResponseDTO createPost(
            Long memberId,
            PostCreateRequestDTO postCreateRequestDTO
    );

    // 게시글 수정
    PostResponseDTO updatePost(
            Long memberId,
            Long postId,
            PostUpdateRequestDTO postUpdateRequestDTO
    );

    // 게시글 삭제
    void deletePost(Long memberId, Long postId);
}
