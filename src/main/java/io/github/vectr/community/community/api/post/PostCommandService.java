package io.github.vectr.community.community.api.post;

import io.github.vectr.community.community.dto.post.PostCreateRequestDTO;
import io.github.vectr.community.community.dto.post.PostResponseDTO;

public interface PostCommandService {

    // 게시글 생성
    PostResponseDTO createPost(Long memberId, PostCreateRequestDTO postCreateRequestDTO);
}
