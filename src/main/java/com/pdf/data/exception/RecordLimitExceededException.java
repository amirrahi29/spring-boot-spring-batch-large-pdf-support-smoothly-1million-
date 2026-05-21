package com.pdf.data.exception;

public class RecordLimitExceededException extends RuntimeException {

	public RecordLimitExceededException(String message) {
		super(message);
	}
}
