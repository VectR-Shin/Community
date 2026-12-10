package io.github.vectr.community.community.api.tag;

import io.github.vectr.community.community.dto.tag.TagCreateRequestDTO;
import io.github.vectr.community.community.dto.tag.TagResponseDTO;

public interface TagCommandService {

    // 게시판에 신규 태그 등록
    TagResponseDTO createTag(Long memberId, Long boardId, TagCreateRequestDTO tagCreateRequestDTO);
}
