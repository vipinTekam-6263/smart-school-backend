package com.dollop.smartschoolbharat.config;

import java.io.IOException;
import java.util.Optional;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.dollop.smartschoolbharat.exception.ExpiredTokenException;
import com.dollop.smartschoolbharat.response.ErrorResponse;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

@Component
public class InvalidUserAuthenticationPoint implements  AuthenticationEntryPoint {

//	@Override
//	public void commence(HttpServletRequest request, HttpServletResponse response,
//			AuthenticationException authException) throws IOException, ServletException {
//		// TODO Auto-generated method stub
//		
//	}
	
	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException {

		// Retrieve stored exception from the request attribute
		Exception exception = (Exception) request.getAttribute("exception");
		System.out.println("EXCEPTION => "+exception);
		 // Default response values
        int status = HttpServletResponse.SC_UNAUTHORIZED;
        String message = "Unauthorized access!";

        // Determine the specific exception type
        if (exception instanceof ExpiredJwtException) {
            message = "Token has expired. Please log in again.";
        } else if (exception instanceof SignatureException) {
            message = "Invalid token signature.";
        } else if (exception instanceof MalformedJwtException) {
            message = "Malformed JWT token.";
        } else if (exception instanceof UnsupportedJwtException) {
            message = "Unsupported JWT token.";
        } else if (exception instanceof ExpiredTokenException) {
            message = exception.getMessage();
        } else {
            message = Optional.ofNullable(authException.getMessage()).orElse("Authentication failed.");
        }

        // Set response properties
        response.setContentType("application/json");
        response.setStatus(status);

        // Write JSON response
        response.getWriter().write(OBJECT_MAPPER.writeValueAsString(ErrorResponse.builder().message(message).build()));
        response.getWriter().flush();
    }
	

}
