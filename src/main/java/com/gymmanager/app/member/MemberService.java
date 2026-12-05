package com.gymmanager.app.member;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

@Service
public class MemberService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final ZoneId GYM_ZONE = ZoneId.of("Asia/Kolkata");

    private final GymMemberRepository memberRepository;

    public MemberService(GymMemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional
    public GymMember create(MemberForm form) {
        GymMember member = new GymMember();
        member.setName(form.getName().trim());
        member.setPhone(form.getPhone().trim());
        member.setEmail(blankToNull(form.getEmail()));
        member.setPlanName(planForDays(form.getDurationDays()));
        member.setStartDate(form.getStartDate());
        member.setValidUntil(form.getStartDate().plusDays(form.getDurationDays() - 1L));
        member.setEnabled(true);
        member.setAttendanceCode(generateUniqueCode());
        return memberRepository.save(member);
    }

    @Transactional
    public GymMember renew(Long id, int days) {
        if (days < 1 || days > 730) throw new IllegalArgumentException("Choose a period from 1 to 730 days.");
        GymMember member = get(id);
        LocalDate today = LocalDate.now(GYM_ZONE);
        LocalDate baseDate = member.getValidUntil().isBefore(today) ? today.minusDays(1) : member.getValidUntil();
        member.setStartDate(today);
        member.setValidUntil(baseDate.plusDays(days));
        member.setPlanName(planForDays(days));
        member.setEnabled(true);
        member.setAttendanceCode(generateUniqueCode());
        return memberRepository.save(member);
    }

    @Transactional
    public GymMember toggleEnabled(Long id) {
        GymMember member = get(id);
        if (!member.isEnabled() && member.getValidUntil().isBefore(LocalDate.now(GYM_ZONE))) {
            throw new IllegalStateException("This membership has expired. Renew it to issue a new attendance code.");
        }
        member.setEnabled(!member.isEnabled());
        return memberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public GymMember get(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found."));
    }

    @Transactional(readOnly = true)
    public List<GymMember> search(String query, String status) {
        LocalDate today = LocalDate.now(GYM_ZONE);
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        String selectedStatus = status == null ? "all" : status.toLowerCase(Locale.ROOT);

        return memberRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(member -> q.isBlank()
                        || member.getName().toLowerCase(Locale.ROOT).contains(q)
                        || member.getPhone().toLowerCase(Locale.ROOT).contains(q)
                        || String.valueOf(member.getId()).equals(q))
                .filter(member -> switch (selectedStatus) {
                    case "active" -> member.hasValidMembership(today);
                    case "expired" -> member.getValidUntil().isBefore(today);
                    case "paused" -> !member.isEnabled() && !member.getValidUntil().isBefore(today);
                    default -> true;
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public long countActive() {
        LocalDate today = LocalDate.now(GYM_ZONE);
        return memberRepository.findAll().stream().filter(member -> member.hasValidMembership(today)).count();
    }

    @Transactional(readOnly = true)
    public long countExpired() {
        LocalDate today = LocalDate.now(GYM_ZONE);
        return memberRepository.findAll().stream().filter(member -> member.getValidUntil().isBefore(today)).count();
    }

    private String generateUniqueCode() {
        for (int attempt = 0; attempt < 100; attempt++) {
            String code = String.format(Locale.ROOT, "%08d", RANDOM.nextInt(100_000_000));
            if (!memberRepository.existsByAttendanceCode(code)) return code;
        }
        throw new IllegalStateException("Could not create a unique attendance code. Try again.");
    }

    private String planForDays(int days) {
        return switch (days) {
            case 30 -> "Monthly";
            case 90 -> "Quarterly";
            case 180 -> "Half-yearly";
            case 365 -> "Yearly";
            default -> "Custom (" + days + " days)";
        };
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
