package io.github.vectr.community.community.entity.systemNotice;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(
        name = "system_notice_view",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_system_notice_view_system_notice_uuid",
                        columnNames = {"system_notice_id", "uuid"}
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SystemNoticeView {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "system_notice_id", nullable = false)
    private SystemNotice systemNotice;

    @Column(nullable = false, length = 50)
    private String uuid;

    @Column(nullable = false)
    private Instant lastViewedAt;

    public SystemNoticeView(
            SystemNotice systemNotice,
            String uuid,
            Instant lastViewedAt
    ) {
        this.systemNotice = Objects.requireNonNull(systemNotice);
        this.uuid = Objects.requireNonNull(uuid);
        this.lastViewedAt = Objects.requireNonNull(lastViewedAt);
    }

    public void updateLastViewedAt(Instant now) {
        this.lastViewedAt = Objects.requireNonNull(now);
    }
}