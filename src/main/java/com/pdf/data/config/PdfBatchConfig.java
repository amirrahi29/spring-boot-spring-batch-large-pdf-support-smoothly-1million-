package com.pdf.data.config;

import com.pdf.data.listener.ContactPdfStepListener;
import com.pdf.data.model.ContactRow;
import com.pdf.data.processor.ContactBatchProcessor;
import com.pdf.data.reader.ContactCsvBatchReader;
import com.pdf.data.writer.ContactPdfBatchWriter;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class PdfBatchConfig {

	@Bean
	public Job contactPdfJob(JobRepository jobRepository, Step contactPdfStep, PdfProperties properties) {
		return new JobBuilder(properties.jobName(), jobRepository)
				.start(contactPdfStep)
				.build();
	}

	@Bean
	public Step contactPdfStep(
			JobRepository jobRepository,
			PlatformTransactionManager transactionManager,
			PdfProperties properties,
			ContactCsvBatchReader reader,
			ContactBatchProcessor processor,
			ContactPdfBatchWriter writer,
			ContactPdfStepListener listener) {
		return new StepBuilder(BatchConstants.STEP_NAME, jobRepository)
				.<ContactRow, ContactRow>chunk(properties.batchSize())
				.transactionManager(transactionManager)
				.reader(reader)
				.processor(processor)
				.writer(writer)
				.listener(listener)
				.build();
	}
}
