package com.pdf.data.processor;

import com.pdf.data.model.ContactRow;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class ContactBatchProcessor implements ItemProcessor<ContactRow, ContactRow> {

	@Override
	public ContactRow process(ContactRow row) {
		Map<String, String> normalized = new LinkedHashMap<>();
		row.values().forEach((field, value) -> normalized.put(field, value.trim()));
		return new ContactRow(normalized);
	}
}
