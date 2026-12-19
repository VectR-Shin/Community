package io.github.vectr.community.message.exception;

import io.github.vectr.community.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum MessageErrorCode implements ErrorCode {
    INVALID_MESSAGE_SEARCH_CONDITION(
            HttpStatus.BAD_REQUEST,
            "INVALID_MESSAGE_SEARCH_CONDITION",
            "읽음 상태는 수신 메시지 검색 시에만 지정할 수 있습니다."
    ),

    SELF_MESSAGE_NOT_ALLOWED(
            HttpStatus.BAD_REQUEST,
            "SELF_MESSAGE_NOT_ALLOWED",
            "자신에게는 메시지를 보낼 수 없습니다."
    ),

    MESSAGE_ACCESS_DENIED(
            HttpStatus.FORBIDDEN,
            "MESSAGE_ACCESS_DENIED",
            "해당 회원에게 메시지를 전송할 권한이 없습니다."
    ),

    MESSAGE_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "MESSAGE_NOT_FOUND",
            "메시지를 찾을 수 없습니다."
    );

    private final HttpStatus status;
    private final String code;
    private final String message;
}
