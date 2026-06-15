package com.dollop.smartschoolbharat.handler;

import java.nio.file.AccessDeniedException;




import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.dollop.smartschoolbharat.exception.BadRequestException;
import com.dollop.smartschoolbharat.exception.ExpiredTokenException;
import com.dollop.smartschoolbharat.exception.InvalidOtpException;
import com.dollop.smartschoolbharat.exception.InvalidResouseException;
import com.dollop.smartschoolbharat.exception.ResourseAlreadyExistsException;
import com.dollop.smartschoolbharat.exception.ResourseNotFoundException;
import com.dollop.smartschoolbharat.response.ErrorResponse;

import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ErrorResponse> handleMethodNotSupportedException(HttpRequestMethodNotSupportedException ex) {

		String details = "Please use the correct HTTP method. Expected: " + ex.getSupportedHttpMethods();
		ErrorResponse errorResponse = new ErrorResponse(HttpStatus.METHOD_NOT_ALLOWED.value(), // 405
				ex.getMessage(), new Date().toString(), details);
		return new ResponseEntity<ErrorResponse>(errorResponse, HttpStatus.METHOD_NOT_ALLOWED);
	}

	@ExceptionHandler(DateTimeParseException.class)
	public ResponseEntity<ErrorResponse> handleDateTimeParseException(DateTimeParseException ex) {
		ErrorResponse errorResponse = new ErrorResponse(HttpStatus.BAD_REQUEST.value(),
				"Invalid date format. Please use 'yyyy-MM-dd HH:mm:ss'.", LocalDateTime.now().toString(),
				"Date : " + ex.getParsedString() // Extracts the incorrect date input
		);

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponse> handleInvalidFormatException(HttpMessageNotReadableException ex) {
		String details = "Validation failed fields.";
		return new ResponseEntity<ErrorResponse>(
				new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Validation Errors", new Date().toString(), details),
				HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> methodArgumentNotValidException(MethodArgumentNotValidException ex) {
		String errorMessages = ex.getBindingResult().getAllErrors().stream()
				.map(DefaultMessageSourceResolvable::getDefaultMessage).collect(Collectors.joining("; "));

		ErrorResponse errorResponse = ErrorResponse
				.builder().status(HttpStatus.BAD_REQUEST.value())
				.message("Validation failed")
				.date(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
				.details(errorMessages).build();

		return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ErrorResponse> handleConstraintViolationException(ConstraintViolationException ex) {
		String details = "Validation failed for one or more fields.";

		// Extract field-specific error messages
		Set<String> fieldErrors = ex.getConstraintViolations().stream()
				.map(violation -> "Field: " + violation.getPropertyPath() + ", Error: " + violation.getMessage())
				.collect(Collectors.toSet());

		return new ResponseEntity<>(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Validation Errors",
				new Date().toString(), details + " " + String.join(". ", fieldErrors)), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ErrorResponse> handleMissingParams(MissingServletRequestParameterException ex) {
		String details = "Missing required parameter: " + ex.getParameterName();
		return new ResponseEntity<ErrorResponse>(
				new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Validation Error", new Date().toString(), details),
				HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(ResourseNotFoundException.class)
	public ResponseEntity<ErrorResponse> resourseNotFound(ResourseNotFoundException ex) {
		String details = "Please Enter Valid Details...";
		ex.printStackTrace();
		return new ResponseEntity<ErrorResponse>(
				new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), new Date().toString(), details),
				HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(ResourseAlreadyExistsException.class)
	public ResponseEntity<ErrorResponse> resourseAlredyExistsException(ResourseAlreadyExistsException ex) {
		String details = ex.getMessage();

		return new ResponseEntity<ErrorResponse>(
				new ErrorResponse(HttpStatus.CONFLICT.value(), ex.getMessage(), new Date().toString(), details),
				HttpStatus.CONFLICT);
		
	}

	@ExceptionHandler(InvalidResouseException.class)
	public ResponseEntity<ErrorResponse> invalidResouseException(InvalidResouseException ex) {
		String details = ex.getMessage(); // This message will be displayed
		return new ResponseEntity<>(
				new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), new Date().toString(), details),
				HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(ExpiredTokenException.class)
	public ResponseEntity<ErrorResponse> name(ExpiredTokenException ex) {
		String details = "Please Enter Valid Details...";

		return new ResponseEntity<ErrorResponse>(
				new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), new Date().toString(), details),
				HttpStatus.UNAUTHORIZED);
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<ErrorResponse> handleMaxSizeException(MaxUploadSizeExceededException ex) {

		return new ResponseEntity<ErrorResponse>(
				ErrorResponse.builder().status(HttpStatus.PAYLOAD_TOO_LARGE.value())
						.message("File size exceeds the maximum limit of 2MB.").date(new Date().toString()).build(),
				HttpStatus.PAYLOAD_TOO_LARGE);
	}

//	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
//	public ResponseEntity<ErrorResponse> handleTypeMismatchException(MethodArgumentTypeMismatchException ex) {
//		String message = "Invalid value for parameter '" + ex.getName() + "'. Expected true or false, but received: "
//				+ ex.getValue();
//
//		ErrorResponse errorResponse = ErrorResponse.builder().status(HttpStatus.BAD_REQUEST.value()).message(message)
//				.date(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
//				.details("Please provide a valid boolean value (true or false).").build();
//
//		return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
//	}
	/*
	 * @ExceptionHandler(RazorpayException.class) public
	 * ResponseEntity<ErrorResponse> RazorpayException(RazorpayException ex) {
	 * String message = "Razorpay error occurred."; ErrorResponse errorResponse =
	 * ErrorResponse.builder().status(HttpStatus.BAD_REQUEST.value()).message(
	 * message) .date(LocalDateTime.now().format(DateTimeFormatter.
	 * ofPattern("yyyy-MM-dd HH:mm:ss")))
	 * .details("Please check the Razorpay request parameters and provide valid inputs."
	 * ).build(); return new ResponseEntity<>(errorResponse,
	 * HttpStatus.BAD_REQUEST); }
	 */

	// For invalid API (NoHandlerFoundException)
	@ExceptionHandler(NoHandlerFoundException.class)
	public ResponseEntity<ErrorResponse> handleNoHandlerFoundException(NoHandlerFoundException ex) {
		String details = "The requested URL was not found on the server: " + ex.getRequestURL();
		ErrorResponse errorResponse = new ErrorResponse(HttpStatus.NOT_FOUND.value(), "URL not found",
				new Date().toString(), details);
		return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex) {
		ErrorResponse error = new ErrorResponse(HttpStatus.FORBIDDEN.value(), ex.getMessage(), new Date().toString(),
				"Access Definde");
		return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ErrorResponse> handleResponseStatusException(ResponseStatusException ex) {
		// Creating an ErrorResponse object with the details of the exception
		ErrorResponse error = new ErrorResponse(ex.getStatusCode().value(), // HTTP status code (e.g., 400, 404)
				ex.getReason(), // Custom message from the exception
				new Date().toString(), // Current timestamp
				"Invalid Enum Value" // A custom error type, you can change this according to the context
		);

		// Returning the response with the error and HTTP status
		return new ResponseEntity<>(error, ex.getStatusCode());
	}
	
		@ExceptionHandler(UsernameNotFoundException.class)
	    public ResponseEntity<ErrorResponse> handleUsernameNotFoundException(
	            UsernameNotFoundException ex) {
			  ErrorResponse error = ErrorResponse.builder()
			            .status(HttpStatus.UNAUTHORIZED.value())
			            .message(ex.getMessage())
			            .date(LocalDateTime.now().toString())
			            .details("Invalid username or user not found")
			            .build();
			  return ResponseEntity
			            .status(HttpStatus.UNAUTHORIZED)
			            .body(error);

}
		@ExceptionHandler(InvalidOtpException.class)
		public ResponseEntity<ErrorResponse>handleInvalidOtpException(InvalidOtpException ex){
			ErrorResponse error= ErrorResponse.builder()
					.status(HttpStatus.UNAUTHORIZED.value())
					.message(ex.getMessage())
					.date(LocalDateTime.now().toString())
					.details("invalid  otp please  confirm the  valid otp ")
					.build();
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(error);
			
		}
		
		@ExceptionHandler(BadRequestException.class)
		public ResponseEntity<ErrorResponse> handleBadRequestException(BadRequestException ex) {

		    ErrorResponse error = ErrorResponse.builder()
		            .status(HttpStatus.BAD_REQUEST.value())
		            .message(ex.getMessage())
		            .date(LocalDateTime.now().toString())
		            .details("Invalid request data")
		            .build();

		    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
		}
}
