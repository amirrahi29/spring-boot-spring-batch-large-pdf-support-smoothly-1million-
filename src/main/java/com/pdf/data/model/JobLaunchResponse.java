package com.pdf.data.model;

public record JobLaunchResponse(
		long jobExecutionId,
		String jobName,
		String status) {
}
