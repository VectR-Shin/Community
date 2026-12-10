package io.github.vectr.community.common.cookie;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ViewCookieType {

    SYSTEM_NOTICE("system_notice_view_uuid"),
    POST("post_view_uuid");

    private final String cookieName;
}