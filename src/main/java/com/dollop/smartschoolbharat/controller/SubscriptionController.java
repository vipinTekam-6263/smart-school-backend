package com.dollop.smartschoolbharat.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dollop.smartschoolbharat.request.SubscriptionRequestDTO;
import com.dollop.smartschoolbharat.response.SubscriptionResponseDTO;
import com.dollop.smartschoolbharat.service.interfaces.SubscriptionService;

@RestController
@RequestMapping("api/subscription")
public class SubscriptionController {

    @Autowired
    private SubscriptionService subscriptionService;

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DISTRICT_ADMIN')")
    @PostMapping
    public ResponseEntity<SubscriptionResponseDTO> create(@RequestBody SubscriptionRequestDTO dto) {
        return ResponseEntity.ok(subscriptionService.createSubscription(dto));
    }

    // ✅ Get by ID (SUPER_ADMIN + DISTRICT_ADMIN)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DISTRICT_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionService.getSubscriptionById(id));
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DISTRICT_ADMIN')")
    @GetMapping
    public ResponseEntity<List<SubscriptionResponseDTO>> getAll() {
        return ResponseEntity.ok(subscriptionService.getAllSubscriptions());
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DISTRICT_ADMIN')")
    @GetMapping("/active")
    public ResponseEntity<List<SubscriptionResponseDTO>> getActive() {
        return ResponseEntity.ok(subscriptionService.getActiveSubscriptions());
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DISTRICT_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<SubscriptionResponseDTO> update(@PathVariable Long id,
                                                          @RequestBody SubscriptionRequestDTO dto) {
        return ResponseEntity.ok(subscriptionService.updateSubscription(id, dto));
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.ok("Subscription deleted successfully");
    }
}