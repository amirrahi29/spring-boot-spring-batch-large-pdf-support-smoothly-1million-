package com.pdf.data.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.stereotype.Component;

@Component
public class ContactPdfStepListener implements StepExecutionListener {

	private static final Logger log = LoggerFactory.getLogger(ContactPdfStepListener.class);

	@Override
	public void beforeStep(StepExecution stepExecution) {
		log.info("Step started: {}", stepExecution.getStepName());
	}

	@Override
	public ExitStatus afterStep(StepExecution stepExecution) {
		log.info("Step finished: {} | status={} | written={}",
				stepExecution.getStepName(), stepExecution.getStatus(), stepExecution.getWriteCount());
		return stepExecution.getExitStatus();
	}
}
