package com.kordyk.arrangementservice.domain.member.repository;

import com.kordyk.arrangementservice.domain.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemberRepository extends JpaRepository<Member, UUID> {
    @Modifying
    @Query("update Member m set m.active=false where m.id=:memberId")
    void inactivateMember(UUID memberId);

    @NonNull
    Optional<Member> findById(@NonNull UUID memberId);

    @Query("select m from Member m where m.group.id in :groupIds")
    List<Member> findByGroupIds(List<UUID> groupIds);
}
