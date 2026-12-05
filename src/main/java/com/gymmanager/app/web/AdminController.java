package com.gymmanager.app.web;

import com.gymmanager.app.attendance.AttendanceRecord;
import com.gymmanager.app.attendance.AttendanceRecordRepository;
import com.gymmanager.app.member.GymMember;
import com.gymmanager.app.member.GymMemberRepository;
import com.gymmanager.app.member.MemberService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Controller
public class AdminController {
    private static final ZoneId GYM_ZONE = ZoneId.of("Asia/Kolkata");

    private final MemberService memberService;
    private final GymMemberRepository memberRepository;
    private final AttendanceRecordRepository attendanceRepository;

    public AdminController(MemberService memberService,
                           GymMemberRepository memberRepository,
                           AttendanceRecordRepository attendanceRepository) {
        this.memberService = memberService;
        this.memberRepository = memberRepository;
        this.attendanceRepository = attendanceRepository;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/admin";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        LocalDate today = LocalDate.now(GYM_ZONE);
        List<GymMember> members = memberRepository.findAllByOrderByCreatedAtDesc();
        long active = members.stream().filter(member -> member.hasValidMembership(today)).count();
        long expired = members.stream().filter(member -> member.getValidUntil().isBefore(today)).count();
        long paused = members.stream().filter(member -> !member.isEnabled() && !member.getValidUntil().isBefore(today)).count();
        long expiringSoon = members.stream()
                .filter(member -> member.hasValidMembership(today))
                .filter(member -> !member.getValidUntil().isAfter(today.plusDays(7)))
                .count();
        List<AttendanceRecord> todayAttendance = attendanceRepository
                .findByAttendanceDateBetweenOrderByAttendedAtDesc(today, today);

        model.addAttribute("active", active);
        model.addAttribute("total", members.size());
        model.addAttribute("expired", expired);
        model.addAttribute("paused", paused);
        model.addAttribute("expiringSoon", expiringSoon);
        model.addAttribute("todayCount", todayAttendance.size());
        model.addAttribute("recentAttendance", attendanceRepository.findTop10ByOrderByAttendedAtDesc());
        model.addAttribute("today", today);
        return "dashboard";
    }

    @GetMapping("/admin/members")
    public String members(@RequestParam(required = false, defaultValue = "") String q,
                          @RequestParam(required = false, defaultValue = "all") String status,
                          Model model) {
        model.addAttribute("members", memberService.search(q, status));
        model.addAttribute("q", q);
        model.addAttribute("status", status);
        model.addAttribute("today", LocalDate.now(GYM_ZONE));
        return "members";
    }

    @GetMapping("/admin/reports")
    public String reports(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false, defaultValue = "") String q,
            Model model) {
        LocalDate today = LocalDate.now(GYM_ZONE);
        LocalDate start = from == null ? today : from;
        LocalDate end = to == null ? today : to;
        if (end.isBefore(start)) {
            LocalDate temp = start;
            start = end;
            end = temp;
        }

        List<AttendanceRecord> records = filterRecords(start, end, q);
        model.addAttribute("records", records);
        model.addAttribute("from", start);
        model.addAttribute("to", end);
        model.addAttribute("q", q);
        model.addAttribute("totalMembers", memberRepository.count());
        model.addAttribute("activeMembers", memberService.countActive());
        model.addAttribute("expiredMembers", memberService.countExpired());
        model.addAttribute("attendanceCount", records.size());
        model.addAttribute("allMembers", memberRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("today", today);
        return "reports";
    }

    @GetMapping("/admin/reports/export")
    public ResponseEntity<byte[]> exportReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false, defaultValue = "") String q) {
        LocalDate today = LocalDate.now(GYM_ZONE);
        LocalDate start = from == null ? today : from;
        LocalDate end = to == null ? today : to;
        if (end.isBefore(start)) {
            LocalDate temp = start;
            start = end;
            end = temp;
        }
        List<AttendanceRecord> records = filterRecords(start, end, q);
        StringBuilder csv = new StringBuilder("Date,Time,Member,Phone,Plan\r\n");
        for (AttendanceRecord record : records) {
            csv.append(csv(record.getAttendanceDate().toString())).append(',')
                    .append(csv(record.getAttendedAt().toLocalTime().withNano(0).toString())).append(',')
                    .append(csv(record.getMember().getName())).append(',')
                    .append(csv(record.getMember().getPhone())).append(',')
                    .append(csv(record.getMember().getPlanName())).append("\r\n");
        }
        byte[] bytes = ("\uFEFF" + csv).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=gym-attendance-report.csv")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(bytes);
    }


    @GetMapping("/admin/reports/members-export")
    public ResponseEntity<byte[]> exportMembers() {
        LocalDate today = LocalDate.now(GYM_ZONE);
        List<GymMember> members = memberRepository.findAllByOrderByCreatedAtDesc();
        StringBuilder csv = new StringBuilder("Member ID,Name,Phone,Email,Plan,Start Date,Valid Until,Status\r\n");
        for (GymMember member : members) {
            csv.append(csv("GYM" + String.format(Locale.ROOT, "%05d", member.getId()))).append(',')
                    .append(csv(member.getName())).append(',')
                    .append(csv(member.getPhone())).append(',')
                    .append(csv(member.getEmail())).append(',')
                    .append(csv(member.getPlanName())).append(',')
                    .append(csv(member.getStartDate().toString())).append(',')
                    .append(csv(member.getValidUntil().toString())).append(',')
                    .append(csv(member.getMembershipStatus(today))).append("\r\n");
        }
        byte[] bytes = ("\uFEFF" + csv).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=gym-member-register.csv")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(bytes);
    }

    private List<AttendanceRecord> filterRecords(LocalDate from, LocalDate to, String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return attendanceRepository.findByAttendanceDateBetweenOrderByAttendedAtDesc(from, to).stream()
                .filter(record -> q.isBlank()
                        || record.getMember().getName().toLowerCase(Locale.ROOT).contains(q)
                        || record.getMember().getPhone().toLowerCase(Locale.ROOT).contains(q))
                .collect(Collectors.toList());
    }

    private String csv(String value) {
        String safe = value == null ? "" : value;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
