package com.resumeanalyzer.service;

import com.resumeanalyzer.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;

/**
 * Extracts plain text from an uploaded resume file (PDF or DOCX) so it can be
 * run through the same analysis pipeline as pasted text. File-format-specific
 * failures (corrupt file, password-protected PDF, empty document) are turned
 * into clear, user-facing messages rather than raw parser exceptions.
 */
@Service
@Slf4j
public class ResumeFileExtractionService {

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024; // 5MB

    public String extractText(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException("No file was uploaded.", HttpStatus.BAD_REQUEST);
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new ApiException("File is too large. Maximum size is 5MB.", HttpStatus.BAD_REQUEST);
        }

        String filename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "";
        String extension = extractExtension(filename);

        String text = switch (extension) {
            case "pdf" -> extractFromPdf(file);
            case "docx" -> extractFromDocx(file);
            default -> throw new ApiException(
                    "Unsupported file type. Please upload a .pdf or .docx file.", HttpStatus.BAD_REQUEST);
        };

        if (text == null || text.isBlank()) {
            throw new ApiException(
                    "Could not extract any text from this file. It may be a scanned image, password-protected, " +
                            "or empty. Try pasting the resume text directly instead.",
                    HttpStatus.BAD_REQUEST
            );
        }

        return text.trim();
    }

    private String extractExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    private String extractFromPdf(MultipartFile file) {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            if (document.isEncrypted()) {
                throw new ApiException(
                        "This PDF is password-protected. Please upload an unprotected file or paste the text directly.",
                        HttpStatus.BAD_REQUEST
                );
            }
            return new PDFTextStripper().getText(document);
        } catch (ApiException e) {
            throw e;
        } catch (IOException e) {
            log.error("Failed to parse uploaded PDF: {}", e.getMessage());
            throw new ApiException(
                    "Could not read this PDF file. It may be corrupted. Try re-saving it or pasting the text directly.",
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    private String extractFromDocx(MultipartFile file) {
        try (XWPFDocument document = new XWPFDocument(file.getInputStream());
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return extractor.getText();
        } catch (IOException e) {
            log.error("Failed to parse uploaded DOCX: {}", e.getMessage());
            throw new ApiException(
                    "Could not read this Word document. It may be corrupted, or an older .doc file rather than " +
                            ".docx. Try re-saving it or pasting the text directly.",
                    HttpStatus.BAD_REQUEST
            );
        }
    }
}
