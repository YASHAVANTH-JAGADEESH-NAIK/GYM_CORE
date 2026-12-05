package com.gymmanager.app.web;

import com.gymmanager.app.member.GymMember;
import com.gymmanager.app.member.MemberForm;
import com.gymmanager.app.member.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.ZoneId;

@Controller
@RequestMapping("/admin/members")
public class MemberController {
    private static final ZoneId GYM_ZONE = ZoneId.of("Asia/Kolkata");

    private final MemberService memberService;
    private final QrCodeService qrCodeService;

    public MemberController(MemberService memberService, QrCodeService qrCodeService) {
        this.memberService = memberService;
        this.qrCodeService = qrCodeService;
    }

    @GetMapping("/new")
    public String newMember(Model model) {
        if (!model.containsAttribute("memberForm")) {
            MemberForm form = new MemberForm();
            form.setStartDate(LocalDate.now(GYM_ZONE));
            form.setDurationDays(30);
            model.addAttribute("memberForm", form);
        }
        return "member-form";
    }

    @PostMapping
    public String createMember(@Valid @ModelAttribute("memberForm") MemberForm form,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) return "member-form";
        GymMember member = memberService.create(form);
        redirectAttributes.addFlashAttribute("successMessage", "Member added and attendance code generated.");
        return "redirect:/admin/members/" + member.getId();
    }

    @GetMapping("/{id}")
    public String memberDetails(@PathVariable Long id, Model model) {
        model.addAttribute("member", memberService.get(id));
        model.addAttribute("today", LocalDate.now(GYM_ZONE));
        return "member-detail";
    }

    @PostMapping("/{id}/renew")
    public String renew(@PathVariable Long id,
                        @RequestParam(defaultValue = "30") int days,
                        RedirectAttributes redirectAttributes) {
        try {
            memberService.renew(id, days);
            redirectAttributes.addFlashAttribute("successMessage", "Membership renewed. A new attendance code has been issued.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/members/" + id;
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            GymMember member = memberService.toggleEnabled(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    member.isEnabled() ? "Attendance code activated." : "Member access paused.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/members/" + id;
    }

    @GetMapping(value = "/{id}/qr.png", produces = MediaType.IMAGE_PNG_VALUE)
    @ResponseBody
    public ResponseEntity<byte[]> qrCode(@PathVariable Long id) {
        GymMember member = memberService.get(id);
        byte[] image = qrCodeService.createAttendanceQr(member.getAttendanceCode());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=member-" + id + "-attendance-qr.png")
                .contentType(MediaType.IMAGE_PNG)
                .body(image);
    }
}
