package com.pdf.data.controller;

import com.pdf.data.config.BatchConstants;
import com.pdf.data.exception.PdfGenerationException;
import com.pdf.data.model.JobLaunchResponse;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pdf")
public class PdfJobController {

	private final JobOperator jobOperator;
	private final Job contactPdfJob;

	public PdfJobController(JobOperator jobOperator, @Qualifier(BatchConstants.JOB_NAME) Job contactPdfJob) {
		this.jobOperator = jobOperator;
		this.contactPdfJob = contactPdfJob;
	}

	@PostMapping("/contacts/generate")
	public JobLaunchResponse launchJob() {
		try {
			var parameters = new JobParametersBuilder()
					.addLong("run.id", System.currentTimeMillis())
					.toJobParameters();

			JobExecution execution = jobOperator.start(contactPdfJob, parameters);

			if (execution.getStatus() != BatchStatus.COMPLETED) {
				throw new PdfGenerationException("Job finished with status: " + execution.getStatus());
			}

			return new JobLaunchResponse(
					execution.getId(),
					contactPdfJob.getName(),
					execution.getStatus().name());
		} catch (Exception ex) {
			throw new PdfGenerationException("Failed to launch job: " + contactPdfJob.getName(), ex);
		}
	}
}
