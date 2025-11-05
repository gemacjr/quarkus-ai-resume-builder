package org.swiftbeard.model;

public class ResumeOptimizationResponse {
    private String message;
    private String atsScore;
    private String improvementSummary;
    private String filename;

    public ResumeOptimizationResponse() {
    }

    public ResumeOptimizationResponse(String message, String atsScore, String improvementSummary, String filename) {
        this.message = message;
        this.atsScore = atsScore;
        this.improvementSummary = improvementSummary;
        this.filename = filename;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getAtsScore() {
        return atsScore;
    }

    public void setAtsScore(String atsScore) {
        this.atsScore = atsScore;
    }

    public String getImprovementSummary() {
        return improvementSummary;
    }

    public void setImprovementSummary(String improvementSummary) {
        this.improvementSummary = improvementSummary;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }
}
