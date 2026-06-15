package com.dollop.smartschoolbharat.request;

import java.time.LocalDate;

import com.dollop.smartschoolbharat.enums.NoticeTarget;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NoticeUpgradeRequest {
	// ✅ Required FK
    @NotNull(message = "School ID is required")
    private Long schoolId;

    // ✅ Optional but controlled
    private Long classId;
    private Long sectionId;

    // ✅ Title validation (trim + size)
    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
    private String title;

    // ✅ Description validation
    @NotBlank(message = "Description is required")
    @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
    private String description;

    // ✅ Enum required
    @NotNull(message = "Notice target is required")
    private NoticeTarget noticeFor;

    private Boolean isActive = true;

    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date cannot be in the past")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @AssertTrue(message = "End date must be after or equal to start date")
    public boolean isValidDateRange() {
        if (startDate == null || endDate == null) return true;
        return !endDate.isBefore(startDate);
    }

    @AssertTrue(message = "Class & Section must belong together")
    public boolean isValidClassSection() {
        // 👉 You can enhance this later via service (DB check)
        if (sectionId != null && classId == null) {
            return false;
        }
        return true;
    }
}
