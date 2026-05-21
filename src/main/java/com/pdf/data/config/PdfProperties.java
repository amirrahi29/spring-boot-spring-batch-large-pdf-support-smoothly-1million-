package com.pdf.data.config;

import com.pdf.data.model.PdfColumn;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.util.List;

@ConfigurationProperties(prefix = "pdf")
public record PdfProperties(
		@DefaultValue(BatchConstants.JOB_NAME) String jobName,
		String inputResource,
		String outputDirectory,
		@DefaultValue("100") int batchSize,
		@DefaultValue("65536") int ioBufferSize,
		@DefaultValue("5000") int logInterval,
		@DefaultValue("500000") long maxRecords,
		String outputFilePrefix,
		String tempFileSuffix,
		String outputFileExtension,
		String timestampPattern,
		String documentTitle,
		String footerTemplate,
		String pageSize,
		float marginLeft,
		float marginRight,
		float marginTop,
		float marginBottom,
		String fontFamily,
		String titleFontFamily,
		String headerFontFamily,
		int titleFontSize,
		int headerFontSize,
		int bodyFontSize,
		float headerCellPadding,
		float bodyCellPadding,
		float titleSpacingAfter,
		float footerSpacingBefore,
		int compressionLevel,
		boolean fullCompression,
		List<PdfColumn> columns) {

	public PdfProperties {
		if (columns == null || columns.isEmpty()) {
			throw new IllegalStateException("pdf.columns must be configured in application.yaml");
		}
	}
}
