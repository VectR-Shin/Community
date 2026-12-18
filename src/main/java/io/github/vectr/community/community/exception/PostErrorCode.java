package io.github.vectr.community.community.exception;

import io.github.vectr.community.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum PostErrorCode implements ErrorCode {
    POST_ACCESS_DENIED(
            HttpStatus.UNAUTHORIZED,
            "POST_ACCESS_DENIED",
            "해당 게시글에 대한 접근 권한이 없습니다."
    ),

    BOARD_ID_REQUIRED(
            HttpStatus.BAD_REQUEST,
            "BOARD_ID_REQUIRED",
            "태그 검색 시 게시판을 지정해야 합니다."
    ),

    POST_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "POST_NOT_FOUND",
            "존재하지 않는 게시글입니다."
    );

    private final HttpStatus status;
    private final String code;
    private final String message;
}
