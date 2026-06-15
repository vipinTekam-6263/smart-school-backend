package com.dollop.smartschoolbharat.service.impl;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.request.PaginationRequest;
import com.dollop.smartschoolbharat.service.interfaces.PaginationService;

@Service
public class PaginationServiceImpl implements PaginationService {

	@Override
	public Pageable getPageable(PaginationRequest paginationRequest) {
		String sortBy = paginationRequest.getSortBy();
		if (sortBy == null || sortBy.isEmpty()) {
            sortBy = "createdAt"; // Default sorting field
        }
		System.out.println("PAGNATION SERVICE => "+sortBy);

		return PageRequest.of(paginationRequest.getPageNumber()-1, paginationRequest.getPageSize(), Sort.by(sortBy).descending());
	}
}
