package com.dollop.smartschoolbharat.service.interfaces;
import java.util.List;
import java.util.Optional;

import com.dollop.smartschoolbharat.entity.SchoolClass;

public interface SchoolClassService {
	
	 SchoolClass createClass(SchoolClass schoolClass);

	    Optional<SchoolClass> getClassById(Long id);

	    List<SchoolClass> getClassesBySchool(Long schoolId);
	    SchoolClass updateClass(Long id, SchoolClass updatedClass);
	    void deleteClass(Long id);
	   
}
