package com.dollop.smartschoolbharat.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dollop.smartschoolbharat.entity.AcademicYear;
import com.dollop.smartschoolbharat.repository.AcademicYearRepository;
import com.dollop.smartschoolbharat.service.interfaces.AcademicYearService;
@Service
public class AcademicYearServiceImpl implements AcademicYearService{
	@Autowired
	private  AcademicYearRepository academicYearRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AcademicYear> getAll() {
        return academicYearRepository.findAll();
    }
}
