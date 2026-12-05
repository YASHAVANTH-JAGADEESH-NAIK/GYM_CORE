package com.gymmanager.app.member;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "gym_members", indexes = {
        @Index(name = "idx_member_phone", columnList = "phone"),
        @Index(name = "idx_member_valid_until", columnList = "valid_until")
})
public class GymMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 24)
    private String phone;

    @Column(length = 150)
    private String email;

    @Column(nullable = false, length = 50)
    private String planName;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(name = "valid_until", nullable = false)
    private LocalDate validUntil;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false, unique = true, length = 8)
    private String attendanceCode;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public boolean hasValidMembership(LocalDate today) {
        return enabled && validUntil != null && !validUntil.isBefore(today);
    }

    public String getMembershipStatus(LocalDate today) {
        if (validUntil != null && validUntil.isBefore(today)) return "Expired";
        if (!enabled) return "Paused";
        return "Active";
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDate validUntil) { this.validUntil = validUntil; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getAttendanceCode() { return attendanceCode; }
    public void setAttendanceCode(String attendanceCode) { this.attendanceCode = attendanceCode; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
