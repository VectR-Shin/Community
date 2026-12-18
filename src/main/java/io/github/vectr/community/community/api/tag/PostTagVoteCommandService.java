package io.github.vectr.community.community.api.tag;

import io.github.vectr.community.community.dto.tag.PostTagResponseDTO;
import io.github.vectr.community.community.dto.tag.TagVote.TagVoteRequestDTO;
import io.github.vectr.community.community.dto.tag.TagVote.TagVoteResult;

public interface PostTagVoteCommandService {

    // 게시글 태그 투표 등록 및 변경
    TagVoteResult setVote(
            Long memberId,
            Long postId,
            Long tagId,
            TagVoteRequestDTO tagVoteRequestDTO
    );

    // 게시글 태그 투표 해제
    PostTagResponseDTO removeVote(
            Long memberId,
            Long postId,
            Long tagId
    );
}