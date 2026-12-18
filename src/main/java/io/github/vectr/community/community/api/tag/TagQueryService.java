package io.github.vectr.community.community.api.tag;

import io.github.vectr.community.community.dto.tag.TagSummaryResponseDTO;

import java.util.List;

public interface TagQueryService {

    // 게시판 태그 전체 목록 조회
    List<TagSummaryResponseDTO> getTags(Long boardId);
}