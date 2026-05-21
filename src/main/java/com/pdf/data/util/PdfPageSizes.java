package com.pdf.data.util;

import com.lowagie.text.PageSize;
import com.lowagie.text.Rectangle;
import com.pdf.data.exception.PdfGenerationException;

public final class PdfPageSizes {

	private PdfPageSizes() {
	}

	public static Rectangle resolve(String pageSize) {
		return switch (pageSize.toUpperCase()) {
			case "A4" -> PageSize.A4;
			case "A4_ROTATE", "A4_LANDSCAPE" -> PageSize.A4.rotate();
			case "LETTER" -> PageSize.LETTER;
			case "LETTER_ROTATE", "LETTER_LANDSCAPE" -> PageSize.LETTER.rotate();
			default -> throw new PdfGenerationException("Unsupported page size: " + pageSize);
		};
	}
}
