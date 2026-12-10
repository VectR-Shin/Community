
package io.github.vectr.community.config.security.oauth2.logout;

import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomLogoutSuccessHandler implements LogoutSuccessHandler {

    private final LogCommandService logCommandService;

    private final CustomOidcLogoutSuccessHandler oidcLogoutSuccessHandler;

    @Override
    public void onLogoutSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {

        // 1. 로그아웃 로그 기록
        if (authentication != null
                && authentication.getPrincipal() instanceof CustomOidcUser principal) {

            Long memberId = principal.getMemberId();

            logCommandService.createLog(
                    memberId,
                    LogActorRole.USER,
                    null,
                    memberId,
                    LogTargetType.MEMBER,
                    LogActionType.LOGOUT,
                    "로그아웃"
            );
        }

        // 2. JSESSIONID 쿠키 삭제
        Cookie cookie = new Cookie("JSESSIONID", null);
        cookie.setPath(
                request.getContextPath().isEmpty()
                        ? "/"
                        : request.getContextPath()
        );
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        cookie.setSecure(request.isSecure());
        response.addCookie(cookie);

        // 3. Keycloak 로그아웃
        oidcLogoutSuccessHandler.onLogoutSuccess(
                request,
                response,
                authentication
        );
    }
}
