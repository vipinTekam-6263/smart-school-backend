package com.dollop.smartschoolbharat.exception;

public class InvalidOtpException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public InvalidOtpException () {
		super();
	}
	public  InvalidOtpException (String message) {
		super(message);
	}

}
