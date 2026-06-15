package com.dollop.smartschoolbharat.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PageResponse <T>{
	private List<T> content;  // List of items
    private int pageNumber;   // Current page number
    private int pageSize;     // Number of items per page
    private int totalPages;   // Total pages
    private boolean isLast;   // Is last page?
    private long totalElements;
}

