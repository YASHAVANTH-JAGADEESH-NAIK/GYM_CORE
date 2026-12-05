package com.gymmanager.app.attendance;

import com.gymmanager.app.member.GymMember;

public record AttendanceResult(boolean success, String message, GymMember member) { }
