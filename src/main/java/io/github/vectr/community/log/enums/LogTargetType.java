package io.github.vectr.community.log.enums;

public enum LogTargetType {
    MEMBER,               // 사용자
    BOARD,                // 게시판
    MANAGER,              // 게시판 관리자 권한
    SUSPENSION,            // 전역 활동 정지
    BOARD_SUSPENSION,      // 게시판 활동 정지
    SYSTEM_NOTICE,         // 전체 공지글
    BOARD_NOTICE,          // 게시판 공지글
    POST,                  // 게시글
    COMMENT,               // 댓글 및 대댓글
    MESSAGE,               // 메시지
    REPORT,                // 신고
    SYSTEM_NOTIFICATION,   // 시스템 알림
    TAG,                   // 게시판에 등록된 태그
    POST_TAG,              // 게시글에 적용된 태그
    PROFILE,               // 프로필
    SYSTEM                 // 시스템 관련 행위
}