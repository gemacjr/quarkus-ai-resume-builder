package org.swiftbeard.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.MultipartForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import org.swiftbeard.model.OptimizationResult;
import org.swiftbeard.model.ResumeOptimizationResponse;
import org.swiftbeard.service.DocumentService;
import org.swiftbeard.service.ResumeOptimizerService;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;

@Path("/api/resume")
@Produces(MediaType.APPLICATION_JSON)
public class ResumeBuilderResource {

    private static final Logger LOG = Logger.getLogger(ResumeBuilderResource.class);

    @Inject
    ResumeOptimizerService resumeOptimizerService;

    @Inject
    DocumentService documentService;

    /**
     * Main endpoint for resume optimization
     * Accepts a DOCX resume file and job description, returns optimized resume
     */
    @POST
    @Path("/optimize")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response optimizeResume(@MultipartForm ResumeUploadForm form) {
        LOG.info("Received resume optimization request");

        try {
            // Validate inputs
            validateUploadForm(form);

            // Read the uploaded file
            byte[] resumeBytes = Files.readAllBytes(form.resumeFile.filePath());

            LOG.info("Processing resume file: " + form.resumeFile.fileName() +
                    " (size: " + resumeBytes.length + " bytes)");
            LOG.info("Job description length: " + form.jobDescription.length() + " characters");

            // Optimize the resume
            OptimizationResult result = resumeOptimizerService.optimizeResume(
                    new ByteArrayInputStream(resumeBytes),
                    form.jobDescription
            );

            // Generate the optimized DOCX
            byte[] optimizedDocx = resumeOptimizerService.generateOptimizedDocx(
                    new ByteArrayInputStream(resumeBytes),
                    result
            );

            // Generate output filename
            String originalFilename = form.resumeFile.fileName();
            String outputFilename = generateOptimizedFilename(originalFilename);

            LOG.info("Successfully optimized resume. ATS Score: " + result.getAtsScore());

            // Return the optimized DOCX file with metadata in headers
            return Response.ok(optimizedDocx)
                    .header("Content-Disposition", "attachment; filename=\"" + outputFilename + "\"")
                    .header("X-ATS-Score", result.getAtsScore())
                    .header("X-Improvements", result.getImprovementSummary())
                    .type("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                    .build();

        } catch (IllegalArgumentException e) {
            LOG.error("Validation error: " + e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Validation error: " + e.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        } catch (IOException e) {
            LOG.error("IO error processing resume: " + e.getMessage(), e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Error processing document: " + e.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        } catch (Exception e) {
            LOG.error("Unexpected error: " + e.getMessage(), e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("An unexpected error occurred: " + e.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }

    /**
     * Endpoint to get optimization details without downloading the file
     * Useful for previewing the optimization results
     */
    @POST
    @Path("/analyze")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response analyzeResume(@MultipartForm ResumeUploadForm form) {
        LOG.info("Received resume analysis request");

        try {
            // Validate inputs
            validateUploadForm(form);

            // Read the uploaded file
            byte[] resumeBytes = Files.readAllBytes(form.resumeFile.filePath());

            // Optimize the resume
            OptimizationResult result = resumeOptimizerService.optimizeResume(
                    new ByteArrayInputStream(resumeBytes),
                    form.jobDescription
            );

            // Return analysis results
            ResumeOptimizationResponse response = new ResumeOptimizationResponse(
                    "Resume analyzed successfully",
                    result.getAtsScore(),
                    result.getImprovementSummary(),
                    form.resumeFile.fileName()
            );

            return Response.ok(response).build();

        } catch (IllegalArgumentException e) {
            LOG.error("Validation error: " + e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Validation error: " + e.getMessage()))
                    .build();
        } catch (Exception e) {
            LOG.error("Error analyzing resume: " + e.getMessage(), e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Error analyzing resume: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Health check endpoint
     */
    @GET
    @Path("/health")
    @Produces(MediaType.TEXT_PLAIN)
    public String health() {
        return "Resume Builder API is running";
    }

    /**
     * Validate the upload form
     */
    private void validateUploadForm(ResumeUploadForm form) {
        if (form.resumeFile == null) {
            throw new IllegalArgumentException("Resume file is required");
        }

        if (form.jobDescription == null || form.jobDescription.trim().isEmpty()) {
            throw new IllegalArgumentException("Job description is required");
        }

        // Check file extension
        String filename = form.resumeFile.fileName().toLowerCase();
        if (!filename.endsWith(".docx")) {
            throw new IllegalArgumentException("Only DOCX files are supported. Please upload a .docx file.");
        }

        // Check file size (limit to 10MB)
        try {
            long fileSize = Files.size(form.resumeFile.filePath());
            if (fileSize > 10 * 1024 * 1024) {
                throw new IllegalArgumentException("File size exceeds 10MB limit");
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Could not read file size");
        }
    }

    /**
     * Generate optimized filename
     */
    private String generateOptimizedFilename(String originalFilename) {
        String nameWithoutExt = originalFilename.replaceFirst("[.][^.]+$", "");
        return nameWithoutExt + "_optimized.docx";
    }

    /**
     * Form for multipart file upload
     */
    public static class ResumeUploadForm {
        @FormParam("resumeFile")
        public FileUpload resumeFile;

        @FormParam("jobDescription")
        public String jobDescription;
    }

    /**
     * Error response DTO
     */
    public static class ErrorResponse {
        public String error;

        public ErrorResponse(String error) {
            this.error = error;
        }
    }
}
