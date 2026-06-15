package com.dollop.smartschoolbharat.request;

import java.time.LocalDate;

import com.dollop.smartschoolbharat.enums.NoticeTarget;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoticeRequest {

    // ✅ REQUIRED IDS
    @NotNull(message = "School ID is required")
    private Long schoolId;
    @NotNull(message = "class ID is required")
    private Long classId;
    
    @NotNull(message = "section ID is required")
    private Long sectionId;

    // ✅ Title
    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
    private String title;

    // ✅ Description
    @NotBlank(message = "Description is required")
    @Size(min = 5, message = "Description must be at least 5 characters")
    private String description;

    // ✅ Enum
    @NotNull(message = "Notice target is required")
    private NoticeTarget noticeFor;

    // ✅ Status
    private Boolean isActive = true;

    // ✅ Dates
    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date cannot be in the past")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;
}