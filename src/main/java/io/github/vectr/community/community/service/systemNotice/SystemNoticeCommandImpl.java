package io.github.vectr.community.community.service.systemNotice;

import io.github.vectr.community.community.api.systemNotice.SystemNoticeCommandService;
import io.github.vectr.community.community.dto.systemNotice.SystemNoticeCreateRequestDTO;
import io.github.vectr.community.community.dto.systemNotice.SystemNoticeResponseDTO;
import io.github.vectr.community.community.entity.systemNotice.SystemNotice;
import io.github.vectr.community.community.repository.jpa.systemNotice.SystemNoticeRepository;
import io.github.vectr.community.log.api.LogCommandService;
import io.github.vectr.community.log.enums.LogActionType;
import io.github.vectr.community.log.enums.LogActorRole;
import io.github.vectr.community.log.enums.LogTargetType;
import io.github.vectr.community.member.api.dto.user.UserSummaryResponseDTO;
import io.github.vectr.community.member.api.service.user.UserQueryService;
import io.github.vectr.community.notification.api.NotificationCommandService;
import io.github.vectr.community.notification.dto.NotificationCreateRequestDTO;
import io.github.vectr.community.notification.enums.NotificationActionType;
import io.github.vectr.community.notification.enums.NotificationTargetType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SystemNoticeCommandImpl implements SystemNoticeCommandService {

    private final SystemNoticeRepository systemNoticeRepository;

    private final UserQueryService userQueryService;
    private final LogCommandService logCommandService;
    private final NotificationCommandService notificationCommandService;

    // 전체 공지글 생성
    @Override
    @Transactional
    public SystemNoticeResponseDTO createSystemNotice(Long memberId, SystemNoticeCreateRequestDTO systemNoticeCreateRequestDTO) {
        // 1. 유효한 사용자 정보 조회
        UserSummaryResponseDTO validUserSummaryInfo = userQueryService.getActiveUserSummaryInfo(memberId);

        // 2. 전체 공지글 생성 및 저장
        SystemNotice systemNotice =
                new SystemNotice(
                        memberId,
                        systemNoticeCreateRequestDTO.title(),
                        systemNoticeCreateRequestDTO.content()
                );

        systemNotice = systemNoticeRepository.save(systemNotice);

        // 3. 로그 생성
        logCommandService.createLog(
                validUserSummaryInfo.memberId(),
                LogActorRole.ADMIN,
                null,
                systemNotice.getId(),
                LogTargetType.SYSTEM_NOTICE,
                LogActionType.CREATE,
                "전체 공지글 생성"
        );

        // 4. 알림 수신 대상 조회
        List<Long> receiverIds = userQueryService.findAllActiveUserIds();

        // 5. 전체 공지글 생성 알림 발송
        notificationCommandService.createBulkNotifications(
                receiverIds,
                new NotificationCreateRequestDTO(
                        null,
                        NotificationActionType.CREATE,
                        "새로운 전체 공지글이 등록되었습니다.",
                        NotificationTargetType.SYSTEM_NOTICE,
                        systemNotice.getId()
                )
        );

        // 6. SystemNoticeResponseDTO 생성 및 반환
        return SystemNoticeResponseDTO.from(
                systemNotice,
                validUserSummaryInfo.nickname(),
                false
        );
    }
}
