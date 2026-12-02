package com.lms.aiservice.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

@Slf4j
@Service
public class TextExtractionService {

    private static final int MAX_EXTRACTED_LENGTH = 100_000; // 100k characters safety limit

    /**
     * Extracts text from PDF bytes using iText7.
     */
    public String extractTextFromPdf(byte[] pdfBytes) {
        if (pdfBytes == null || pdfBytes.length == 0) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        try (InputStream is = new ByteArrayInputStream(pdfBytes);
             PdfReader reader = new PdfReader(is);
             PdfDocument pdfDoc = new PdfDocument(reader)) {

            int numPages = pdfDoc.getNumberOfPages();
            for (int i = 1; i <= numPages; i++) {
                String pageText = PdfTextExtractor.getTextFromPage(pdfDoc.getPage(i));
                if (pageText != null && !pageText.isBlank()) {
                    sb.append("--- Page ").append(i).append(" ---\n");
                    sb.append(pageText.trim()).append("\n\n");
                }
                if (sb.length() >= MAX_EXTRACTED_LENGTH) {
                    log.warn("Extracted text reached limit of {} chars, truncating PDF extraction", MAX_EXTRACTED_LENGTH);
                    break;
                }
            }
        } catch (Exception e) {
            log.error("Failed to extract text from PDF: {}", e.getMessage());
        }

        return cleanText(sb.toString());
    }

    /**
     * Cleans and normalizes plain text / markdown.
     */
    public String cleanText(String rawText) {
        if (rawText == null) return "";
        // Strip excessive whitespace, non-printable control chars, preserving newlines
        return rawText.replaceAll("\r\n", "\n")
                .replaceAll("[\u0000-\u0008\u000B\u000C\u000E-\u001F]", "")
                .replaceAll("\n{3,}", "\n\n")
                .trim();
    }
}

