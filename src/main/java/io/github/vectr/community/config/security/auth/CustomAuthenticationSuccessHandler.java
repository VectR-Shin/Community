package io.github.vectr.community.config.security.auth;

import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationSuccessHandler
        implements AuthenticationSuccessHandler {

    private final LogCommandService logCommandService;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        CustomOidcUser principal =
                (CustomOidcUser) authentication.getPrincipal();

        Long memberId = principal.getMemberId();

        logCommandService.createLog(
                memberId,
                LogActorRole.USER,
                null,
                memberId,
                LogTargetType.MEMBER,
                LogActionType.LOGIN,
                "로그인"
        );

        response.sendRedirect("/");
    }
}