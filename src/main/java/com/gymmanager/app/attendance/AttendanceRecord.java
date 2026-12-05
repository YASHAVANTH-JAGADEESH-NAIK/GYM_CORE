package com.gymmanager.app.attendance;

import com.gymmanager.app.member.GymMember;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "attendance_records", uniqueConstraints = {
        @UniqueConstraint(name = "uk_member_attendance_day", columnNames = {"member_id", "attendance_date"})
}, indexes = {
        @Index(name = "idx_attendance_date", columnList = "attendance_date")
})
public class AttendanceRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private GymMember member;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Column(nullable = false)
    private LocalDateTime attendedAt;

    protected AttendanceRecord() { }

    public AttendanceRecord(GymMember member, LocalDate attendanceDate, LocalDateTime attendedAt) {
        this.member = member;
        this.attendanceDate = attendanceDate;
        this.attendedAt = attendedAt;
    }

    public Long getId() { return id; }
    public GymMember getMember() { return member; }
    public LocalDate getAttendanceDate() { return attendanceDate; }
    public LocalDateTime getAttendedAt() { return attendedAt; }
}
