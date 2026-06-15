package com.dollop.smartschoolbharat.response;

import java.time.LocalDate;

import com.dollop.smartschoolbharat.enums.UserStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubscriptionResponseDTO {

    private Long id;

    // 🔥 School details (MUST)
    private Long schoolId;
    private String schoolName;

    // 🔥 Optional (indirect via school)
    private String districtName;

    // 🔗 Plan
    private Long planId;
    private String planName;

    // 💰 Amount snapshot
    private Double amount;

    // 📅 Dates
    private LocalDate startDate;
    private LocalDate endDate;

    // ⚙️ Status
    private UserStatus status;
}