package io.github.vectr.community.notification.enums;

public enum NotificationActionType {
    CREATE,     // 생성
    UPDATE,     // 수정
    DELETE,     // 삭제
    RESTORE,    // 복구
    GRANT,      // 권한 부여
    REVOKE,     // 권한 해제 및 박탈
    SUSPEND,    // 활동 정지
    UNSUSPEND,  // 활동 정지 해제
    CLOSE,      // 폐쇄
    REOPEN,     // 폐쇄 복구
    RECEIVE,    // 메시지 수신
    POPULAR,    // 인기글, 인기댓글
    BROADCAST   // 시스템 알림
}
