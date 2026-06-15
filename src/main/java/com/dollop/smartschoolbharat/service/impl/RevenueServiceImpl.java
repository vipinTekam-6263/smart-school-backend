package com.dollop.smartschoolbharat.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.entity.Subscription;
import com.dollop.smartschoolbharat.enums.UserStatus;
import com.dollop.smartschoolbharat.repository.SubscriptionRepository;
import com.dollop.smartschoolbharat.service.interfaces.RevenueService;
@Service
public class RevenueServiceImpl implements RevenueService{
	  @Autowired
	    private SubscriptionRepository subscriptionRepository;

	    // 💰 Total Revenue
	    @Override
	    public Double getTotalRevenue() {

	        List<Subscription> subscriptions = subscriptionRepository.findByStatus(UserStatus.ACTIVE);

	        return subscriptions.stream()
	                .mapToDouble(Subscription::getAmount)
	                .sum();
	    }

	    // 💰 Revenue by District
	    @Override
	    public Double getRevenueByDistrict(Long districtId) {

	        List<Subscription> subscriptions = subscriptionRepository
	                .findBySchool_District_IdAndStatus(districtId, UserStatus.ACTIVE);

	        return subscriptions.stream()
	                .mapToDouble(Subscription::getAmount)
	                .sum();
	    }
	    // 💰 Revenue by Plan
	    @Override
	    public Double getRevenueByPlan(Long planId) {

	        List<Subscription> subscriptions = subscriptionRepository
	                .findByPlan_IdAndStatus(planId, UserStatus.ACTIVE);

	        return subscriptions.stream()
	                .mapToDouble(Subscription::getAmount)
	                .sum();
	    }
	    
	    public Double getRevenueByDateRange(LocalDate fromDate, LocalDate toDate) {

	        return subscriptionRepository
	                .findByStartDateBetween(fromDate, toDate)
	                .stream()
	                .mapToDouble(Subscription::getAmount)
	                .sum();
	    }
}
