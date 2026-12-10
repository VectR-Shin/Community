package io.github.vectr.community.community.controller;

import io.github.vectr.community.common.dto.PageResponseDTO;
import io.github.vectr.community.community.api.board.BoardCommandService;
import io.github.vectr.community.community.api.board.BoardFavoriteQueryService;
import io.github.vectr.community.community.dto.board.BoardCreateRequestDTO;
import io.github.vectr.community.community.dto.board.BoardResponseDTO;
import io.github.vectr.community.community.dto.board.BoardSummaryResponseDTO;
import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class BoardController {

    private final BoardFavoriteQueryService boardFavoriteQueryService;
    private final BoardCommandService boardCommandService;

    // 내가 즐겨찾기 한 게시판 목록 조회
    @GetMapping("/users/me/favorite-boards")
    public PageResponseDTO<BoardSummaryResponseDTO> getMyFavoriteBoards(
            @AuthenticationPrincipal CustomOidcUser principal,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "{validation.page.min}") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "{validation.size.min}") @Max(value = 100, message = "{validation.size.max}") int size
    ) {
        return boardFavoriteQueryService.getFavoriteBoards(principal.getMemberId(), page, size);
    }

    // 게시판 생성
    @PostMapping("/boards")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BoardResponseDTO> createBoard(
            @AuthenticationPrincipal CustomOidcUser principal,
            @Valid @RequestBody BoardCreateRequestDTO boardCreateRequestDTO
    ) {
        BoardResponseDTO response = boardCommandService.createBoard(principal.getMemberId(), boardCreateRequestDTO);

        URI location = URI.create("/boards/" + response.boardId());

        return ResponseEntity.created(location).body(response);
    }
}
