package io.github.vectr.community.community.service.board;

import io.github.vectr.community.community.api.board.BoardFavoriteCommandService;
import io.github.vectr.community.community.repository.jpa.board.BoardFavoriteRepository;
import io.github.vectr.community.community.repository.jpa.board.BoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardFavoriteCommandServiceImpl implements BoardFavoriteCommandService {

    private final BoardRepository boardRepository;
    private final BoardFavoriteRepository boardFavoriteRepository;

    // 특정 사용자의 모든 게시판 즐겨찾기 정보 삭제
    @Override
    @Transactional
    public void deleteAllBoardFavoriteByMemberId(Long memberId) {

        // 즐겨찾기한 게시판 ID 목록 조회
        List<Long> boardIds =
                boardFavoriteRepository.findAllBoardIdsByMemberId(memberId);

        if (boardIds.isEmpty()) {
            return;
        }

        // 게시판 즐겨찾기 수 감소
        boardRepository.decrementFavoriteCounts(boardIds);

        // 즐겨찾기 관계 삭제
        boardFavoriteRepository.deleteAllByMemberId(memberId);
    }
}
