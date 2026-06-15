package com.dollop.smartschoolbharat.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.dollop.smartschoolbharat.request.LoginRequest;
import com.dollop.smartschoolbharat.response.ApiResponse;
import com.dollop.smartschoolbharat.response.LoginResponse;
import com.dollop.smartschoolbharat.service.interfaces.AuthService;

public class AuthServiceController {
	
@Autowired
private   AuthService authService;

@PostMapping("/login")
public ResponseEntity <ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request) {

    ApiResponse<LoginResponse> response = authService.login(request);
    if (Boolean.TRUE.equals(response.isStatus())) {
        return ResponseEntity.ok(response);
    }

    return ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(response);

}
}
