package io.github.vectr.community.notification.enums;

public enum NotificationTargetType {
    BOARD,                  // 게시판
    MANAGER,                // 게시판 관리자 권한
    SUSPENSION,             // 전역 활동 정지
    BOARD_SUSPENSION,       // 게시판 활동 정지
    SYSTEM_NOTICE,          // 전체 공지글
    BOARD_NOTICE,           // 게시판 공지글
    POST,                   // 게시글
    COMMENT,                // 댓글 및 대댓글
    MESSAGE,                // 메시지
    SYSTEM_NOTIFICATION     // 시스템 아림
}
