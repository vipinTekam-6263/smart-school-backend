package com.dollop.smartschoolbharat.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dollop.smartschoolbharat.entity.Plan;
import com.dollop.smartschoolbharat.entity.School;
import com.dollop.smartschoolbharat.entity.Subscription;
import com.dollop.smartschoolbharat.enums.UserStatus;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.repository.PlanRepository;
import com.dollop.smartschoolbharat.repository.SchoolRepository;
import com.dollop.smartschoolbharat.repository.SubscriptionRepository;
import com.dollop.smartschoolbharat.request.SubscriptionRequestDTO;
import com.dollop.smartschoolbharat.response.SubscriptionResponseDTO;
import com.dollop.smartschoolbharat.service.interfaces.SubscriptionService;
@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private PlanRepository planRepository;

    @Autowired
    private SchoolRepository schoolRepository;

    // ================= CREATE =================
    @Override
    public SubscriptionResponseDTO createSubscription(SubscriptionRequestDTO requestDTO) {

        School school = schoolRepository.findById(requestDTO.getSchoolId())
                .orElseThrow(() -> new ResourseNotFoundException(
                        "School not found with id: " + requestDTO.getSchoolId()));

        Plan plan = planRepository.findById(requestDTO.getPlanId())
                .orElseThrow(() -> new ResourseNotFoundException(
                        "Plan not found with id: " + requestDTO.getPlanId()));

        if (requestDTO.getEndDate() != null &&
                requestDTO.getStartDate() != null &&
                requestDTO.getEndDate().isBefore(requestDTO.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        Subscription subscription = Subscription.builder()
                .school(school)
                .plan(plan)
                .startDate(requestDTO.getStartDate())
                .endDate(requestDTO.getEndDate())
                .status(requestDTO.getStatus() != null ? requestDTO.getStatus() : UserStatus.ACTIVE)
                .amount(plan.getPrice())
                .build();

        return mapToResponse(subscriptionRepository.save(subscription));
    }

    // ================= GET BY ID =================
    @Override
    public SubscriptionResponseDTO getSubscriptionById(Long subscriptionId) {

        Subscription sub = subscriptionRepository.findByIdWithRelations(subscriptionId)
                .orElseThrow(() -> new ResourseNotFoundException(
                        "Subscription not found with id: " + subscriptionId));

        return mapToResponse(sub);
    }

    // ================= GET ALL =================
    @Override
    public List<SubscriptionResponseDTO> getAllSubscriptions() {

        return subscriptionRepository.findAllWithRelations()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ================= ACTIVE =================
    @Override
    public List<SubscriptionResponseDTO> getActiveSubscriptions() {

        return subscriptionRepository.findByStatus(UserStatus.ACTIVE)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ================= UPDATE =================
    @Override
    public SubscriptionResponseDTO updateSubscription(Long subscriptionId, SubscriptionRequestDTO requestDTO) {

        Subscription sub = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourseNotFoundException(
                        "Subscription not found with id: " + subscriptionId));

        Plan plan = planRepository.findById(requestDTO.getPlanId())
                .orElseThrow(() -> new ResourseNotFoundException(
                        "Plan not found with id: " + requestDTO.getPlanId()));

        sub.setPlan(plan);
        sub.setStartDate(requestDTO.getStartDate());
        sub.setEndDate(requestDTO.getEndDate());
        sub.setStatus(requestDTO.getStatus() != null ? requestDTO.getStatus() : sub.getStatus());
        sub.setAmount(plan.getPrice());

        return mapToResponse(subscriptionRepository.save(sub));
    }

    // ================= DELETE =================
    @Override
    public void deleteSubscription(Long subscriptionId) {

        Subscription sub = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourseNotFoundException(
                        "Subscription not found with id: " + subscriptionId));

        subscriptionRepository.delete(sub);
    }

    // ================= MAPPER (SAFE VERSION) =================
    private SubscriptionResponseDTO mapToResponse(Subscription sub) {

        SubscriptionResponseDTO dto = new SubscriptionResponseDTO();

        dto.setId(sub.getId());

        // 🔥 SAFE NULL CHECKS (IMPORTANT)
        if (sub.getSchool() != null) {
            dto.setSchoolId(sub.getSchool().getId());
            dto.setSchoolName(sub.getSchool().getSchoolName());

            if (sub.getSchool().getDistrict() != null) {
                dto.setDistrictName(sub.getSchool().getDistrict().getDistrictName());
            }
        }

        if (sub.getPlan() != null) {
            dto.setPlanId(sub.getPlan().getId());
            dto.setPlanName(sub.getPlan().getPlanName());
        }

        dto.setAmount(sub.getAmount());
        dto.setStartDate(sub.getStartDate());
        dto.setEndDate(sub.getEndDate());
        dto.setStatus(sub.getStatus());

        return dto;
    }
}