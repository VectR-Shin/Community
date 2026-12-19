package io.github.vectr.community.community.service.boardManager;

import io.github.vectr.community.community.api.boardManager.BoardManagerQueryService;
import io.github.vectr.community.community.repository.jpa.board.BoardManagerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BoardManagerQueryServiceImpl implements BoardManagerQueryService {

    private final BoardManagerRepository boardManagerRepository;

    @Override
    @Transactional(readOnly = true)
    public boolean isManager(Long memberId) {
        return boardManagerRepository.existsByMemberId(memberId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Long> findManagedBoardId(Long memberId) {
        return boardManagerRepository.findBoardIdByMemberId(memberId);
    }
}