package io.github.vectr.community.member.controller;

import io.github.vectr.community.config.security.oauth2.user.CustomOidcUser;
import io.github.vectr.community.member.api.service.suspension.SuspensionQueryService;
import io.github.vectr.community.common.dto.CurrentSuspensionResponseDTO;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import io.github.vectr.community.member.dto.suspension.SuspensionResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/suspensions")
public class SuspensionController {

    private final UserQueryService userQueryService;
    private final SuspensionQueryService suspensionQueryService;

    @GetMapping("/me")
    public CurrentSuspensionResponseDTO<SuspensionResponseDTO> getCurrentSuspension(@AuthenticationPrincipal CustomOidcUser principal) {
        Long memberId = principal.getMemberId();

        userQueryService.validateUser(memberId);
        return suspensionQueryService.getCurrentSuspension(memberId);
    }
}
