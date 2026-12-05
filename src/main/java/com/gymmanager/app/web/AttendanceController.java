package com.gymmanager.app.web;

import com.gymmanager.app.attendance.AttendanceResult;
import com.gymmanager.app.attendance.AttendanceService;
import com.gymmanager.app.member.GymMember;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.ZoneId;

@Controller
public class AttendanceController {
    private static final ZoneId GYM_ZONE = ZoneId.of("Asia/Kolkata");
    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/attendance")
    public String attendancePage(@RequestParam(required = false) String code, Model model) {
        GymMember member = attendanceService.findMemberByCode(code);
        model.addAttribute("code", code == null ? "" : code.trim());
        model.addAttribute("member", member);
        model.addAttribute("today", LocalDate.now(GYM_ZONE));
        model.addAttribute("validCode", member != null && member.hasValidMembership(LocalDate.now(GYM_ZONE)));
        return "attendance";
    }

    @PostMapping("/attendance")
    public String submitAttendance(@RequestParam String code, RedirectAttributes redirectAttributes) {
        AttendanceResult result = attendanceService.markAttendance(code);
        redirectAttributes.addFlashAttribute("attendanceMessage", result.message());
        redirectAttributes.addFlashAttribute("attendanceSuccess", result.success());
        return "redirect:/attendance";
    }
}
