package io.github.vectr.community.community.exception;

import io.github.vectr.community.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum TagErrorCode implements ErrorCode {
    TAG_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "TAG_NOT_FOUND",
            "태그를 찾을 수 없습니다."
    ),

    CANNOT_USE_SAME_TAG(
            HttpStatus.CONFLICT,
            "CANNOT_USE_SAME_TAG",
            "동일한 태그를 여러 개 지정할 수 없습니다."
    ),

    TAG_LIMIT_EXCEEDED(
            HttpStatus.BAD_REQUEST,
            "TAG_LIMIT_EXCEEDED",
            "태그 등록 가능 개수를 초과했습니다."
    ),

    DUPLICATE_TAG_NAME(
            HttpStatus.CONFLICT,
            "DUPLICATE_TAG_NAME",
            "게시판에 동일한 태그 명이 이미 등록되어 있습니다."
    );

    private final HttpStatus status;
    private final String code;
    private final String message;
}
