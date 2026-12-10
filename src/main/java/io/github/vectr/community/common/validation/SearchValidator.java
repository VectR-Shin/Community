package io.github.vectr.community.common.validation;

import io.github.vectr.community.common.exception.BusinessException;
import io.github.vectr.community.common.exception.CommonErrorCode;

import java.time.Instant;

public final class SearchValidator {

    private SearchValidator() {}

    // 검색 시간 범위 검증
    public static void validateTimeRange(
            Instant startAt,
            Instant endAt
    ) {
        if (startAt != null
                && endAt != null
                && !startAt.isBefore(endAt)) {
            throw new BusinessException(
                    CommonErrorCode.INVALID_TIME_RANGE
            );
        }
    }

    // 검색어 정규화
    public static String normalizeKeyword(String keyword) {
        if (keyword == null) {
            return null;
        }

        String normalized = keyword.strip();

        return normalized.isBlank() ? null : normalized;
    }

    // 검색어 유형 검증
    public static void validateKeywordType(
            String keyword,
            Enum<?> keywordType
    ) {
        if (keyword != null
                && !keyword.isBlank()
                && keywordType == null) {
            throw new BusinessException(
                    CommonErrorCode.INVALID_SEARCH_CONDITION
            );
        }
    }

    // 검색어의 양의 정수 변환 및 검증
    public static long parsePositiveLong(String keyword) {
        try {
            long value = Long.parseLong(keyword);

            if (value <= 0) {
                throw new BusinessException(
                        CommonErrorCode.INVALID_SEARCH_KEYWORD
                );
            }

            return value;
        } catch (NumberFormatException e) {
            throw new BusinessException(
                    CommonErrorCode.INVALID_SEARCH_KEYWORD
            );
        }
    }
}