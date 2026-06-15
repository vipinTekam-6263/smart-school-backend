package com.dollop.smartschoolbharat.service.interfaces;


import org.springframework.data.domain.Pageable;

import com.dollop.smartschoolbharat.request.PaginationRequest;

public interface PaginationService {
	public Pageable getPageable(PaginationRequest paginationRequest);

}
