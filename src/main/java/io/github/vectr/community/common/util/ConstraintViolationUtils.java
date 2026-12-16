package io.github.vectr.community.common.util;

import org.hibernate.exception.ConstraintViolationException;

public final class ConstraintViolationUtils {

    private ConstraintViolationUtils() {
    }

    // 특정 제약조건 위반 여부 확인
    public static boolean isConstraintViolation(
            Throwable throwable,
            String constraintName
    ) {
        Throwable cause = throwable;

        while (cause != null) {
            if (cause instanceof ConstraintViolationException exception) {
                String violatedConstraint = exception.getConstraintName();

                if (violatedConstraint != null) {
                    return violatedConstraint.equals(constraintName)
                            || violatedConstraint.endsWith("." + constraintName);
                }
            }

            cause = cause.getCause();
        }

        return false;
    }
}