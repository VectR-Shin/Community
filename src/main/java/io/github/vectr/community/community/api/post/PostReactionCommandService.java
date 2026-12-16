package io.github.vectr.community.community.api.post;

import io.github.vectr.community.community.dto.post.postReaction.PostReactionRequestDTO;
import io.github.vectr.community.community.dto.post.postReaction.PostReactionResponseDTO;
import io.github.vectr.community.community.dto.post.postReaction.PostReactionResult;

public interface PostReactionCommandService {

    // 게시글에 추천, 비추천 지정 혹은 변경
    PostReactionResult setReaction(
            Long memberId,
            Long postId,
            PostReactionRequestDTO postReactionRequestDTO
    );

    // 게시글의 추천, 비추천 해제
    PostReactionResponseDTO removeReaction(
            Long memberId,
            Long postId
    );
}