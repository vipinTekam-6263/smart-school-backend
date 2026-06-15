package com.dollop.smartschoolbharat.request;

import com.dollop.smartschoolbharat.enums.TeacherStatus;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TeacherStatusUpdateRequest {
	 @NotNull
	    private TeacherStatus status;
}
