package io.github.vectr.community.community.exception;

import io.github.vectr.community.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum SystemNoticeErrorCode implements ErrorCode {
    SYSTEM_NOTICE_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "SYSTEM_NOTICE_NOT_FOUND",
            "전체 공지글을 찾을 수 없습니다."
    );

    private final HttpStatus status;
    private final String code;
    private final String message;
}
