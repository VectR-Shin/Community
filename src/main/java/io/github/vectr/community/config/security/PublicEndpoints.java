package io.github.vectr.community.config.security;

public final class PublicEndpoints {

    private PublicEndpoints() {}

    public static final String[] GET = {
            "/system-notices",
            "/system-notices/{systemNoticeId}",
            "/categories",
            "/posts",
            "/posts/{postId}",
            "/boards/{boardId}/tags",
            "/notices",
            "/notices/{noticeId}"
    };

    public static final String[] POST = {
            // 비인증 접근을 허용할 POST API
    };

    public static final String[] ALL = {
            "/error"
    };
}