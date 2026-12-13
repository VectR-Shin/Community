package io.github.vectr.community.community.api.comment;

import io.github.vectr.community.community.dto.comment.CommentCreateRequestDTO;
import io.github.vectr.community.community.dto.comment.CommentResponseDTO;

public interface CommentCommandService {

    // 댓글, 대댓글 생성
    CommentResponseDTO createComment(Long memberId, CommentCreateRequestDTO commentCreateRequestDTO);
}
