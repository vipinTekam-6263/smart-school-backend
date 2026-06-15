package com.dollop.smartschoolbharat.service.interfaces;

import java.time.LocalDate;

public interface RevenueService {
	 Double getTotalRevenue();

	    Double getRevenueByDistrict(Long districtId);

	    Double getRevenueByPlan(Long planId);
	    Double getRevenueByDateRange(LocalDate fromDate, LocalDate toDate);}
