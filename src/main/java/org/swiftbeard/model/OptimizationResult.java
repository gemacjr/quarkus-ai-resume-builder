package org.swiftbeard.model;

public class OptimizationResult {
    private String optimizedContent;
    private String atsScore;
    private String improvementSummary;

    public OptimizationResult() {
    }

    public OptimizationResult(String optimizedContent, String atsScore, String improvementSummary) {
        this.optimizedContent = optimizedContent;
        this.atsScore = atsScore;
        this.improvementSummary = improvementSummary;
    }

    public String getOptimizedContent() {
        return optimizedContent;
    }

    public void setOptimizedContent(String optimizedContent) {
        this.optimizedContent = optimizedContent;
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
}
