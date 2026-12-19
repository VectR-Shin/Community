package io.github.vectr.community.member.repository;

import io.github.vectr.community.member.entity.Profile;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Long> {

    // 사용자 식별자를 기반으로 프로필 단건 조회
    Optional<Profile> findByMember_Id(Long memberId);

    // 사용자 프로필 조회 및 비관적 쓰기 락 획득
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT p
    FROM Profile p
    WHERE p.member.id = :memberId
    """)
    Optional<Profile> findByMemberIdForUpdate(
            @Param("memberId") Long memberId
    );

    // nickname 의 유무 조회
    boolean existsByNickname(String nickname);

    // 특정 사용자의 Profile 정보 삭제
    void deleteByMember_Id(Long memberId);

    /*
        중복 닉네임 존재 여부 확인
        자신의 현재 닉네임은 포함 안 함
     */
    boolean existsByNicknameAndMember_IdNot(String nickname, Long memberId);

    // 특정 사용자의 프로필 공개 여부 조회
    @Query("""
            SELECT p.isPublicProfile
            FROM Profile p
            WHERE p.member.id = :memberId
            """)
    Optional<Boolean> findPublicProfileByMemberId(@Param("memberId") Long memberId);

    // 닉네임 부분 일치 검색을 통한 회원 ID 목록 조회
    @Query("""
    SELECT p.member.id
    FROM Profile p
    WHERE p.member.deletedAt IS NULL
      AND LOWER(p.nickname) LIKE
          LOWER(CONCAT('%', :keyword, '%')) ESCAPE '!'
    """)
    List<Long> findAllMemberIdsByNickname(
            @Param("keyword") String keyword
    );
}