package org.swiftbeard.service;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.poi.xwpf.usermodel.*;
import org.jboss.logging.Logger;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@ApplicationScoped
public class DocumentService {

    private static final Logger LOG = Logger.getLogger(DocumentService.class);

    /**
     * Extract text content from a DOCX file
     */
    public String extractTextFromDocx(InputStream inputStream) throws IOException {
        StringBuilder content = new StringBuilder();

        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            // Extract text from paragraphs
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            for (XWPFParagraph paragraph : paragraphs) {
                content.append(paragraph.getText()).append("\n");
            }

            // Extract text from tables
            List<XWPFTable> tables = document.getTables();
            for (XWPFTable table : tables) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        content.append(cell.getText()).append("\t");
                    }
                    content.append("\n");
                }
            }
        }

        LOG.info("Extracted " + content.length() + " characters from DOCX");
        return content.toString();
    }

    /**
     * Create a new DOCX document from structured content
     */
    public byte[] createDocxFromContent(String content) throws IOException {
        XWPFDocument document = new XWPFDocument();

        try {
            // Split content into lines and create paragraphs
            String[] lines = content.split("\n");

            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    // Add empty paragraph for spacing
                    document.createParagraph();
                    continue;
                }

                XWPFParagraph paragraph = document.createParagraph();
                XWPFRun run = paragraph.createRun();

                // Apply basic formatting based on content patterns
                if (isHeading(line)) {
                    run.setBold(true);
                    run.setFontSize(14);
                } else if (isSectionHeader(line)) {
                    run.setBold(true);
                    run.setFontSize(12);
                } else {
                    run.setFontSize(11);
                }

                run.setText(line);
                run.setFontFamily("Calibri");
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.write(outputStream);

            LOG.info("Created DOCX with " + lines.length + " lines");
            return outputStream.toByteArray();
        } finally {
            document.close();
        }
    }

    /**
     * Update an existing DOCX document with new content while preserving formatting
     */
    public byte[] updateDocxContent(InputStream originalDocx, String newContent) throws IOException {
        XWPFDocument document = new XWPFDocument(originalDocx);

        try {
            // Clear existing content
            clearDocumentContent(document);

            // Add new content
            String[] lines = newContent.split("\n");

            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    document.createParagraph();
                    continue;
                }

                XWPFParagraph paragraph = document.createParagraph();
                XWPFRun run = paragraph.createRun();

                // Apply formatting based on content
                if (isHeading(line)) {
                    run.setBold(true);
                    run.setFontSize(14);
                } else if (isSectionHeader(line)) {
                    run.setBold(true);
                    run.setFontSize(12);
                } else {
                    run.setFontSize(11);
                }

                run.setText(line);
                run.setFontFamily("Calibri");
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.write(outputStream);

            LOG.info("Updated DOCX with " + lines.length + " lines");
            return outputStream.toByteArray();
        } finally {
            document.close();
        }
    }

    /**
     * Clear all content from the document
     */
    private void clearDocumentContent(XWPFDocument document) {
        // Remove all paragraphs
        int paragraphCount = document.getParagraphs().size();
        for (int i = paragraphCount - 1; i >= 0; i--) {
            document.removeBodyElement(i);
        }

        // Remove all tables
        List<XWPFTable> tables = document.getTables();
        for (int i = tables.size() - 1; i >= 0; i--) {
            document.removeBodyElement(document.getPosOfTable(tables.get(i)));
        }
    }

    /**
     * Check if a line is a heading (typically all caps or starts with name)
     */
    private boolean isHeading(String line) {
        String trimmed = line.trim();
        return trimmed.length() < 50 &&
               (trimmed.equals(trimmed.toUpperCase()) ||
                isContactInfo(trimmed));
    }

    /**
     * Check if a line is a section header (common resume sections)
     */
    private boolean isSectionHeader(String line) {
        String upper = line.trim().toUpperCase();
        return upper.matches("^[A-Z\\s]+:?$") &&
               (upper.contains("EXPERIENCE") ||
                upper.contains("EDUCATION") ||
                upper.contains("SKILLS") ||
                upper.contains("SUMMARY") ||
                upper.contains("OBJECTIVE") ||
                upper.contains("PROJECTS") ||
                upper.contains("CERTIFICATIONS") ||
                upper.contains("ACHIEVEMENTS"));
    }

    /**
     * Check if a line contains contact information
     */
    private boolean isContactInfo(String line) {
        return line.contains("@") ||
               line.contains("linkedin.com") ||
               line.matches(".*\\d{3}[-.]?\\d{3}[-.]?\\d{4}.*");
    }
}
