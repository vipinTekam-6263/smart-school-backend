package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;

import com.dollop.smartschoolbharat.request.NoticeRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.NoticeResponse;

public interface NoticeService {


	    // ✅ Create
	    ApiResponse<Long> createNotice(NoticeRequest request);

	    // ✅ Update
	    ApiResponse<Void> updateNotice(Long noticeId, NoticeRequest request);

	    // ✅ Deactivate
	    ApiResponse<Void> deactivateNotice(Long noticeId);

	    // ✅ Get all notices of a school
	    ApiResponse<List<NoticeResponse>> getSchoolNotices(Long schoolId);

	    // ✅ Parent visible notices
	    ApiResponse<List<NoticeResponse>> getParentVisibleNotices(
	            Long schoolId,
	            Long classId,
	            Long sectionId
	    );

	    // ✅ Teacher visible notices
	    ApiResponse<List<NoticeResponse>> getTeacherVisibleNotices(
	            Long schoolId,
	            Long classId,
	            Long sectionId
	    );
	}
