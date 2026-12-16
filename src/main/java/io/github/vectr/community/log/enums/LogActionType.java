package io.github.vectr.community.log.enums;

public enum LogActionType {
    CREATE,                // 생성
    UPDATE,                // 수정
    DELETE,                // 삭제
    RESTORE,               // 복구
    GRANT,                 // 권한 부여
    REVOKE,                // 권한 해제 및 박탈
    DELEGATE,              // 권한 위임
    SUSPEND,               // 활동 정지
    UNSUSPEND,             // 활동 정지 해제
    CLOSE,                 // 폐쇄
    REOPEN,                // 폐쇄 복구
    SET_READ_ONLY,         // 읽기 전용 설정
    UNSET_READ_ONLY,       // 읽기 전용 해제
    SET_ADMIN_READ_ONLY,   // 운영자의 읽기 전용 설정
    UNSET_ADMIN_READ_ONLY, // 운영자의 읽기 전용 해제
    PROCESS,               // 신고 처리
    SEND,                  // 전송
    BLOCK,                 // 차단
    UNBLOCK,               // 차단 해제
    LOGIN,                 // 로그인
    LOGOUT,                // 로그아웃
    LIKE,                  // 추천
    DISLIKE,               // 비추천
    REMOVE_REACTION,       // 추천 비추천 해제
    RELEVANT,              // 관련 있음
    IRRELEVANT,            // 관련 없음
    REMOVE_VOTE,           // 태그 투표 해제
    FAVORITE,              // 즐겨찾기
    UNFAVORITE             // 즐겨찾기 해제
}