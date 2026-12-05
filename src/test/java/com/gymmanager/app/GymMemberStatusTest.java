package com.gymmanager.app;

import com.gymmanager.app.member.GymMember;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class GymMemberStatusTest {
    @Test
    void membershipIsValidThroughItsExpiryDate() {
        GymMember member = new GymMember();
        member.setEnabled(true);
        member.setValidUntil(LocalDate.of(2026, 12, 5));

        assertTrue(member.hasValidMembership(LocalDate.of(2026, 12, 5)));
        assertFalse(member.hasValidMembership(LocalDate.of(2026, 12, 6)));
    }

    @Test
    void pausedMemberCannotUseAttendanceCodeEvenWhenDateIsValid() {
        GymMember member = new GymMember();
        member.setEnabled(false);
        member.setValidUntil(LocalDate.of(2026, 12, 31));

        assertFalse(member.hasValidMembership(LocalDate.of(2026, 12, 5)));
        assertEquals("Paused", member.getMembershipStatus(LocalDate.of(2026, 12, 5)));
    }
}
