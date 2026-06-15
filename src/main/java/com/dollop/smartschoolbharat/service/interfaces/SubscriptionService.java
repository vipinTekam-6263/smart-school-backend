package com.dollop.smartschoolbharat.service.interfaces;

import java.util.List;

import com.dollop.smartschoolbharat.request.SubscriptionRequestDTO;
import com.dollop.smartschoolbharat.response.SubscriptionResponseDTO;

public interface SubscriptionService {
	SubscriptionResponseDTO createSubscription(SubscriptionRequestDTO requestDTO);

    SubscriptionResponseDTO updateSubscription(Long subscriptionId, SubscriptionRequestDTO requestDTO);

    SubscriptionResponseDTO getSubscriptionById(Long subscriptionId);

    List<SubscriptionResponseDTO> getAllSubscriptions();

    List<SubscriptionResponseDTO> getActiveSubscriptions();

    void deleteSubscription(Long subscriptionId);
}
