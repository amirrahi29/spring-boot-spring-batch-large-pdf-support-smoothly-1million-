package com.pdf.data.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(PdfGenerationException.class)
	public ResponseEntity<ProblemDetail> handlePdfGeneration(PdfGenerationException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
		problem.setTitle("PDF Generation Failed");
		problem.setProperty("errorCode", "PDF_GENERATION_FAILED");
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
	}

	@ExceptionHandler(RecordLimitExceededException.class)
	public ResponseEntity<ProblemDetail> handleRecordLimit(RecordLimitExceededException ex) {
		HttpStatusCode status = HttpStatusCode.valueOf(413);
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
		problem.setTitle("Record Limit Exceeded");
		problem.setProperty("errorCode", "PDF_LIMIT_EXCEEDED");
		return ResponseEntity.status(status).body(problem);
	}
}
