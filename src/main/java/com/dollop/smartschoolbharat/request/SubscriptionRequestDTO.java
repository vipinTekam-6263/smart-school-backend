package com.dollop.smartschoolbharat.request;

import java.time.LocalDate;

import com.dollop.smartschoolbharat.enums.UserStatus;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubscriptionRequestDTO {

    @NotNull(message = "School Id is required")
    @Positive(message = "School Id must be greater than 0")
    private Long schoolId;

    @NotNull(message = "Plan Id is required")
    @Positive(message = "Plan Id must be greater than 0")
    private Long planId;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    // optional
    private UserStatus status;

    // 🔥 Custom validation: startDate < endDate
    @AssertTrue(message = "Start date must be before end date")
    public boolean isDateValid() {
        if (startDate == null || endDate == null) {
            return true; // handled by @NotNull
        }
        return startDate.isBefore(endDate);
    }
}