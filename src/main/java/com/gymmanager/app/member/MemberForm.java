package com.gymmanager.app.member;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.ZoneId;

public class MemberForm {
    @NotBlank(message = "Enter the member's name")
    private String name;

    @NotBlank(message = "Enter a phone number")
    @Pattern(regexp = "^[0-9+()\\- ]{7,24}$", message = "Enter a valid phone number")
    private String phone;

    @Email(message = "Enter a valid email address")
    private String email;

    @NotNull(message = "Choose a start date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate = LocalDate.now(ZoneId.of("Asia/Kolkata"));

    @NotNull(message = "Choose the membership period")
    @Min(value = 1, message = "Period must be at least 1 day")
    @Max(value = 730, message = "Period cannot exceed 730 days")
    private Integer durationDays = 30;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public Integer getDurationDays() { return durationDays; }
    public void setDurationDays(Integer durationDays) { this.durationDays = durationDays; }
}
