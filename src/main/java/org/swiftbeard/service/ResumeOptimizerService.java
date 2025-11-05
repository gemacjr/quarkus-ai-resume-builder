package org.swiftbeard.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;
import org.swiftbeard.Bot;
import org.swiftbeard.model.OptimizationResult;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

@ApplicationScoped
public class ResumeOptimizerService {

    private static final Logger LOG = Logger.getLogger(ResumeOptimizerService.class);

    @Inject
    Bot bot;

    @Inject
    DocumentService documentService;

    /**
     * Main method to optimize a resume based on a job description
     *
     * @param resumeInputStream Input stream of the original DOCX resume
     * @param jobDescription    The job description to optimize against
     * @return OptimizationResult containing the optimized content and analysis
     * @throws IOException if document processing fails
     */
    public OptimizationResult optimizeResume(InputStream resumeInputStream, String jobDescription) throws IOException {
        LOG.info("Starting resume optimization process");

        // Step 1: Extract text from the original resume
        LOG.info("Extracting text from resume DOCX");
        String originalResumeContent = documentService.extractTextFromDocx(resumeInputStream);

        if (originalResumeContent == null || originalResumeContent.trim().isEmpty()) {
            throw new IllegalArgumentException("Resume content is empty or could not be extracted");
        }

        LOG.info("Extracted resume content: " + originalResumeContent.length() + " characters");

        // Step 2: Use AI to optimize the resume
        LOG.info("Calling AI service to optimize resume");
        String optimizedContent = bot.optimizeResume(jobDescription, originalResumeContent);

        if (optimizedContent == null || optimizedContent.trim().isEmpty()) {
            throw new RuntimeException("AI failed to generate optimized resume content");
        }

        LOG.info("Received optimized content: " + optimizedContent.length() + " characters");

        // Step 3: Analyze the optimized resume for ATS score
        LOG.info("Analyzing ATS score");
        String atsAnalysis = bot.analyzeResumeATS(jobDescription, optimizedContent);

        // Step 4: Parse the ATS analysis
        String atsScore = extractAtsScore(atsAnalysis);
        String improvements = extractImprovements(atsAnalysis);

        LOG.info("Optimization complete - ATS Score: " + atsScore);

        return new OptimizationResult(optimizedContent, atsScore, improvements);
    }

    /**
     * Generate an optimized DOCX file from the optimization result
     *
     * @param originalResumeStream Original resume stream (for format preservation)
     * @param optimizationResult   The optimization result
     * @return Byte array of the optimized DOCX file
     * @throws IOException if document creation fails
     */
    public byte[] generateOptimizedDocx(InputStream originalResumeStream, OptimizationResult optimizationResult) throws IOException {
        LOG.info("Generating optimized DOCX file");

        // Try to update the original document to preserve some formatting
        // If that fails, create a new document
        try {
            return documentService.updateDocxContent(originalResumeStream, optimizationResult.getOptimizedContent());
        } catch (Exception e) {
            LOG.warn("Failed to update original document, creating new one: " + e.getMessage());
            return documentService.createDocxFromContent(optimizationResult.getOptimizedContent());
        }
    }

    /**
     * Complete optimization pipeline: takes resume input stream and returns optimized DOCX bytes
     */
    public OptimizationResult optimizeAndGenerate(byte[] resumeBytes, String jobDescription) throws IOException {
        // First optimization pass
        OptimizationResult result = optimizeResume(new ByteArrayInputStream(resumeBytes), jobDescription);

        // Generate DOCX from optimized content
        byte[] optimizedDocx = generateOptimizedDocx(new ByteArrayInputStream(resumeBytes), result);

        // Store the DOCX bytes in a way that can be retrieved later
        // For now, we'll just return the result and handle the DOCX separately
        return result;
    }

    /**
     * Extract ATS score from the analysis response
     */
    private String extractAtsScore(String analysis) {
        try {
            String[] lines = analysis.split("\n");
            for (String line : lines) {
                if (line.trim().startsWith("ATS_SCORE:")) {
                    String score = line.substring(line.indexOf(":") + 1).trim();
                    // Validate it's a number
                    Integer.parseInt(score);
                    return score;
                }
            }
        } catch (Exception e) {
            LOG.warn("Failed to extract ATS score, using default: " + e.getMessage());
        }
        return "N/A";
    }

    /**
     * Extract improvements summary from the analysis response
     */
    private String extractImprovements(String analysis) {
        try {
            String[] lines = analysis.split("\n");
            for (String line : lines) {
                if (line.trim().startsWith("IMPROVEMENTS:")) {
                    return line.substring(line.indexOf(":") + 1).trim();
                }
            }
        } catch (Exception e) {
            LOG.warn("Failed to extract improvements: " + e.getMessage());
        }
        return "Resume optimized for ATS compatibility";
    }
}
