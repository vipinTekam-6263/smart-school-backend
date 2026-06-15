package com.dollop.smartschoolbharat.response;
import java.time.LocalDate;

import com.dollop.smartschoolbharat.enums.NoticeTarget;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class NoticeResponse {
	    private Long id;

	    // ✅ Instead of full object → send useful readable data
	    private Long schoolId;
	    private String schoolName;

	    private Long classId;
	    private String className;

	    private Long sectionId;
	    private String sectionName;

	    private String title;
	    private String description;

	    private NoticeTarget noticeFor;

	    private Boolean isActive;

	    private LocalDate startDate;
	    private LocalDate endDate;

	    // ✅ Audit fields (very useful in real apps)
	    private Long createdBy;
	    private Long updatedBy;
	}

