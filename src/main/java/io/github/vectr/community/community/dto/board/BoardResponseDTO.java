package io.github.vectr.community.community.dto.board;

import io.github.vectr.community.community.entity.board.Board;
import io.github.vectr.community.community.enums.BoardStatus;
import io.github.vectr.community.member.api.dto.user.UserSummaryResponseDTO;

import java.time.Instant;
import java.util.List;

public record BoardResponseDTO(
        long boardId,
        String boardName,
        long categoryId,
        String categoryName,
        String description,
        BoardStatus boardStatus,
        boolean isFavorite,
        long favoriteCount,
        List<UserSummaryResponseDTO> managers,
        Instant createdAt
) {
    public static BoardResponseDTO from(
            Board board,
            boolean isFavorite,
            List<UserSummaryResponseDTO> managers
    ) {
        return new BoardResponseDTO(
                board.getId(),
                board.getName(),
                board.getCategory().getId(),
                board.getCategory().getName(),
                board.getDescription(),
                board.getBoardStatus(),
                isFavorite,
                board.getFavoriteCount(),
                managers,
                board.getCreatedAt()
        );
    }
}