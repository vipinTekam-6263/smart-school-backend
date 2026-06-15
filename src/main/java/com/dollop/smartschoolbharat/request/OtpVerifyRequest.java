package com.dollop.smartschoolbharat.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class OtpVerifyRequest {
    private String username; // ya email/phone
    private String otp;
}
