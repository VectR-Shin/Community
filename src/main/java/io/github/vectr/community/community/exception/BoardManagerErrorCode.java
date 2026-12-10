package io.github.vectr.community.community.exception;

import io.github.vectr.community.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum BoardManagerErrorCode implements ErrorCode {
    ALREADY_BOARD_MANAGER(
            HttpStatus.CONFLICT,
            "ALREADY_BOARD_MANAGER",
            "이미 다른 게시판의 관리자입니다."
    );

    private final HttpStatus status;
    private final String code;
    private final String message;
}
