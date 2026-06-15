package com.dollop.smartschoolbharat.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.dollop.smartschoolbharat.entity.TempUser;
import com.dollop.smartschoolbharat.request.TempUserRequest;
import com.dollop.smartschoolbharat.response.TempUserResponseDTO;
import com.dollop.smartschoolbharat.service.interfaces.TempUserService;


@Controller
@RequestMapping("/api/temp-data")
public class TempUserController {
	
	@Autowired
	private TempUserService tempUserService;

    
    @PostMapping("/fetch-pending")
    public ResponseEntity<TempUserResponseDTO> fetchPendingData(@RequestBody TempUserRequest request) {
        TempUserResponseDTO response = tempUserService.fetchPendingData(request);
        return ResponseEntity.ok(response);
    }


@GetMapping("/pending")
public Page<TempUser> getPendingTempUsers(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
) {
    Pageable pageable = PageRequest.of(page, size);
    return tempUserService.findAllByStatus("PENDING", pageable);
}


}
