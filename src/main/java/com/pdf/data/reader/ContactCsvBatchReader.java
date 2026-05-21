package com.pdf.data.reader;

import com.pdf.data.config.PdfProperties;
import com.pdf.data.exception.PdfGenerationException;
import com.pdf.data.exception.RecordLimitExceededException;
import com.pdf.data.model.ContactRow;
import com.pdf.data.model.PdfColumn;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamException;
import org.springframework.batch.infrastructure.item.ItemStreamReader;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@StepScope
public class ContactCsvBatchReader implements ItemStreamReader<ContactRow> {

	private final ResourceLoader resourceLoader;
	private final PdfProperties properties;
	private final List<String> fields;

	private BufferedReader reader;
	private Map<String, Integer> columnIndexes;
	private long processed;

	public ContactCsvBatchReader(ResourceLoader resourceLoader, PdfProperties properties) {
		this.resourceLoader = resourceLoader;
		this.properties = properties;
		this.fields = properties.columns().stream().map(PdfColumn::field).toList();
	}

	@Override
	public void open(ExecutionContext executionContext) throws ItemStreamException {
		var resource = resourceLoader.getResource(properties.inputResource());
		if (!resource.exists()) {
			throw new PdfGenerationException("Input CSV not found: " + properties.inputResource());
		}

		try {
			reader = new BufferedReader(
					new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8),
					properties.ioBufferSize());
			String header = reader.readLine();
			columnIndexes = header == null ? Map.of() : mapHeaderIndexes(header);
			processed = 0;
		} catch (PdfGenerationException ex) {
			throw ex;
		} catch (Exception ex) {
			throw new ItemStreamException("Failed to open CSV reader", ex);
		}
	}

	@Override
	public ContactRow read() {
		if (reader == null || columnIndexes.isEmpty()) {
			return null;
		}

		try {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.isBlank()) {
					continue;
				}
				Map<String, String> values = parseLine(line, columnIndexes);
				if (values == null) {
					continue;
				}
				if (++processed > properties.maxRecords()) {
					throw new RecordLimitExceededException(
							"CSV exceeds max allowed records: " + properties.maxRecords());
				}
				return new ContactRow(values);
			}
			return null;
		} catch (RecordLimitExceededException ex) {
			throw ex;
		} catch (Exception ex) {
			throw new PdfGenerationException("Failed to read CSV row", ex);
		}
	}

	@Override
	public void close() throws ItemStreamException {
		if (reader == null) {
			return;
		}
		try {
			reader.close();
		} catch (Exception ex) {
			throw new ItemStreamException("Failed to close CSV reader", ex);
		}
	}

	private Map<String, Integer> mapHeaderIndexes(String headerLine) {
		String[] headers = headerLine.split(",", -1);
		Map<String, Integer> headerIndexes = new HashMap<>();
		for (int i = 0; i < headers.length; i++) {
			headerIndexes.put(headers[i].trim().toLowerCase(), i);
		}

		Map<String, Integer> resolved = new LinkedHashMap<>();
		for (String field : fields) {
			Integer index = headerIndexes.get(field.toLowerCase());
			if (index == null) {
				throw new PdfGenerationException("CSV header missing required column: " + field);
			}
			resolved.put(field, index);
		}
		return resolved;
	}

	private Map<String, String> parseLine(String line, Map<String, Integer> indexes) {
		String[] values = line.split(",", -1);
		Map<String, String> row = new LinkedHashMap<>();
		for (Map.Entry<String, Integer> entry : indexes.entrySet()) {
			int index = entry.getValue();
			if (index >= values.length) {
				return null;
			}
			String value = values[index];
			if (value.isBlank()) {
				return null;
			}
			row.put(entry.getKey(), value);
		}
		return row;
	}
}
