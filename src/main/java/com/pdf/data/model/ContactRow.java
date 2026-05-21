package com.pdf.data.model;

import java.util.Map;

public record ContactRow(Map<String, String> values) {

	public ContactRow {
		values = Map.copyOf(values);
	}

	public String getOrDefault(String field, String defaultValue) {
		return values.getOrDefault(field, defaultValue);
	}
}
