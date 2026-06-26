package com.cdsi.spms;

public class ParameterException extends RuntimeException {
	
	private static final long serialVersionUID = 1L;

	private String errorCode;

	public ParameterException(String errorMessage) {
		super(errorMessage);
	}
	
	public ParameterException(String errorMessage, String errorCode) {
		super(errorMessage);
		this.errorCode = errorCode;
	}
	
	public ParameterException(String errorMessage, Throwable error) {
		super(errorMessage, error);
	}

	public String getErrorCode() {
		return errorCode;
	}
	
}
