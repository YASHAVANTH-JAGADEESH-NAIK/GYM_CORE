package com.gymmanager.app.member;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GymMemberRepository extends JpaRepository<GymMember, Long> {
    Optional<GymMember> findByAttendanceCode(String attendanceCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from GymMember m where m.attendanceCode = :code")
    Optional<GymMember> findByAttendanceCodeForUpdate(@Param("code") String code);
    boolean existsByAttendanceCode(String attendanceCode);
    List<GymMember> findAllByOrderByCreatedAtDesc();
}
