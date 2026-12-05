package com.gymmanager.app.attendance;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    boolean existsByMember_IdAndAttendanceDate(Long memberId, LocalDate attendanceDate);
    @EntityGraph(attributePaths = "member")
    List<AttendanceRecord> findTop10ByOrderByAttendedAtDesc();

    @EntityGraph(attributePaths = "member")
    List<AttendanceRecord> findByAttendanceDateBetweenOrderByAttendedAtDesc(LocalDate from, LocalDate to);
}
