package com.gymmanager.app.attendance;

import com.gymmanager.app.member.GymMember;
import com.gymmanager.app.member.GymMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class AttendanceService {
    private static final ZoneId GYM_ZONE = ZoneId.of("Asia/Kolkata");

    private final GymMemberRepository memberRepository;
    private final AttendanceRecordRepository attendanceRepository;

    public AttendanceService(GymMemberRepository memberRepository,
                             AttendanceRecordRepository attendanceRepository) {
        this.memberRepository = memberRepository;
        this.attendanceRepository = attendanceRepository;
    }

    @Transactional(readOnly = true)
    public GymMember findMemberByCode(String code) {
        if (code == null || code.isBlank()) return null;
        return memberRepository.findByAttendanceCode(code.trim()).orElse(null);
    }

    @Transactional
    public AttendanceResult markAttendance(String code) {
        GymMember member = code == null || code.isBlank()
                ? null
                : memberRepository.findByAttendanceCodeForUpdate(code.trim()).orElse(null);
        if (member == null) {
            return new AttendanceResult(false, "That attendance code was not recognised. Check the code and try again.", null);
        }

        LocalDate today = LocalDate.now(GYM_ZONE);
        if (!member.isEnabled()) {
            return new AttendanceResult(false, "This membership is paused. Please contact the gym administrator.", member);
        }
        if (member.getValidUntil().isBefore(today)) {
            return new AttendanceResult(false, "This membership has expired. Please recharge your membership at the gym.", member);
        }
        if (attendanceRepository.existsByMember_IdAndAttendanceDate(member.getId(), today)) {
            return new AttendanceResult(false, "Attendance has already been recorded for today.", member);
        }

        attendanceRepository.save(new AttendanceRecord(member, today, LocalDateTime.now(GYM_ZONE)));
        return new AttendanceResult(true, "Attendance marked successfully. Have a great workout!", member);
    }
}
