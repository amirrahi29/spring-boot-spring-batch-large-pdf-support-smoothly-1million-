package com.pdf.data.writer;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.pdf.data.config.PdfProperties;
import com.pdf.data.exception.PdfGenerationException;
import com.pdf.data.model.ContactRow;
import com.pdf.data.model.PdfColumn;
import com.pdf.data.util.PdfOutputPaths;
import com.pdf.data.util.PdfPageSizes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamException;
import org.springframework.batch.infrastructure.item.ItemStreamWriter;
import org.springframework.stereotype.Component;

import java.io.BufferedOutputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Component
@StepScope
public class ContactPdfBatchWriter implements ItemStreamWriter<ContactRow> {

	private static final Logger log = LoggerFactory.getLogger(ContactPdfBatchWriter.class);

	private final PdfProperties properties;
	private final List<PdfColumn> columns;
	private final float[] columnWidths;
	private final Font titleFont;
	private final Font headerFont;
	private final Font bodyFont;

	private Path tempFile;
	private Path outputFile;
	private Document document;
	private OutputStream outputStream;
	private PdfPTable table;
	private int pendingRows;
	private long totalWritten;

	public ContactPdfBatchWriter(PdfProperties properties) {
		this.properties = properties;
		this.columns = List.copyOf(properties.columns());
		this.columnWidths = new float[columns.size()];
		for (int i = 0; i < columns.size(); i++) {
			columnWidths[i] = columns.get(i).width();
		}
		this.titleFont = FontFactory.getFont(properties.titleFontFamily(), properties.titleFontSize());
		this.headerFont = FontFactory.getFont(properties.headerFontFamily(), properties.headerFontSize());
		this.bodyFont = FontFactory.getFont(properties.fontFamily(), properties.bodyFontSize());
	}

	@Override
	public void open(ExecutionContext executionContext) throws ItemStreamException {
		try {
			PdfOutputPaths.ResolvedPaths paths = PdfOutputPaths.resolve(properties);
			tempFile = paths.tempFile();
			outputFile = paths.outputFile();

			outputStream = new BufferedOutputStream(
					Files.newOutputStream(tempFile), properties.ioBufferSize());

			document = new Document(
					PdfPageSizes.resolve(properties.pageSize()),
					properties.marginLeft(),
					properties.marginRight(),
					properties.marginTop(),
					properties.marginBottom());

			PdfWriter pdfWriter = PdfWriter.getInstance(document, outputStream);
			if (properties.fullCompression()) {
				pdfWriter.setFullCompression();
			}
			pdfWriter.setCompressionLevel(properties.compressionLevel());
			document.open();

			Paragraph title = new Paragraph(properties.documentTitle(), titleFont);
			title.setAlignment(Element.ALIGN_CENTER);
			title.setSpacingAfter(properties.titleSpacingAfter());
			document.add(title);

			table = newTable();
			pendingRows = 0;
			totalWritten = 0;
		} catch (Exception ex) {
			throw new ItemStreamException("Failed to open PDF writer", ex);
		}
	}

	@Override
	public void write(Chunk<? extends ContactRow> chunk) {
		try {
			for (ContactRow row : chunk) {
				for (PdfColumn column : columns) {
					addCell(table, row.getOrDefault(column.field(), ""), bodyFont, false);
				}
				pendingRows++;
				totalWritten++;
				if (totalWritten % properties.logInterval() == 0) {
					log.info("PDF progress: {} rows", totalWritten);
				}
			}
			flushTable();
		} catch (Exception ex) {
			throw new PdfGenerationException("Failed to write PDF chunk", ex);
		}
	}

	@Override
	public void close() throws ItemStreamException {
		try {
			if (document != null && document.isOpen()) {
				flushTable();
				Paragraph footer = new Paragraph(properties.footerTemplate().formatted(totalWritten), bodyFont);
				footer.setSpacingBefore(properties.footerSpacingBefore());
				document.add(footer);
				document.close();
			}
			if (outputStream != null) {
				outputStream.close();
			}
			moveTempToOutput();
			log.info("PDF saved: {} ({} rows)", outputFile, totalWritten);
		} catch (Exception ex) {
			if (tempFile != null) {
				try {
					Files.deleteIfExists(tempFile);
				} catch (Exception ignored) {
					// best-effort cleanup
				}
			}
			throw new ItemStreamException("Failed to close PDF writer", ex);
		}
	}

	private void flushTable() throws Exception {
		if (pendingRows == 0) {
			return;
		}
		document.add(table);
		table = newTable();
		pendingRows = 0;
	}

	private PdfPTable newTable() throws Exception {
		PdfPTable pdfTable = new PdfPTable(columns.size());
		pdfTable.setWidthPercentage(100f);
		pdfTable.setWidths(columnWidths);
		pdfTable.setHeaderRows(1);
		for (PdfColumn column : columns) {
			addCell(pdfTable, column.header(), headerFont, true);
		}
		return pdfTable;
	}

	private void addCell(PdfPTable pdfTable, String text, Font font, boolean header) {
		PdfPCell cell = new PdfPCell(new Phrase(text, font));
		cell.setPadding(header ? properties.headerCellPadding() : properties.bodyCellPadding());
		if (header) {
			cell.setHorizontalAlignment(Element.ALIGN_CENTER);
		}
		pdfTable.addCell(cell);
	}

	private void moveTempToOutput() throws Exception {
		try {
			Files.move(tempFile, outputFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (AtomicMoveNotSupportedException ex) {
			Files.move(tempFile, outputFile, StandardCopyOption.REPLACE_EXISTING);
		}
	}
}
