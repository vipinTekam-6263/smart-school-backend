package com.dollop.smartschoolbharat.exception;

public class ResourseAlreadyExistsException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public ResourseAlreadyExistsException() {
		super();
	}

	public ResourseAlreadyExistsException(String message) {
		super(message);
	}

}
