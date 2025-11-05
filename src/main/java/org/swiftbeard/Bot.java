package org.swiftbeard;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import io.quarkiverse.langchain4j.RegisterAiService;

/**
 * AI Service for resume optimization and general chat functionality
 */
@RegisterAiService
public interface Bot {

    @SystemMessage("""
            You are an AI named Bob answering questions about financial products.
            Your response must be polite, use the same language as the question, and be relevant to the question.

            When you don't know, respond that you don't know the answer and the bank will contact the customer directly.
            """)
    String chat(@UserMessage String question);

    /**
     * Optimize a resume based on a job description to improve ATS (Applicant Tracking System) score
     */
    @SystemMessage("""
            You are an expert resume optimization AI specializing in ATS (Applicant Tracking System) optimization.
            Your task is to rewrite and optimize resumes to maximize their ATS score for specific job descriptions.

            Key principles:
            1. Match keywords from the job description naturally throughout the resume
            2. Use industry-standard section headers (SUMMARY, EXPERIENCE, EDUCATION, SKILLS, etc.)
            3. Incorporate relevant technical skills, tools, and technologies mentioned in the job description
            4. Quantify achievements with metrics when possible
            5. Align the professional summary with the job requirements
            6. Use action verbs and achievement-focused language
            7. Ensure proper formatting that ATS systems can parse
            8. Maintain the candidate's actual experience but optimize the presentation
            9. Don't fabricate experiences or skills, only enhance presentation

            Return ONLY the optimized resume content in plain text format, maintaining professional resume structure.
            Do NOT include any explanations, comments, or metadata - just the resume content itself.
            """)
    String optimizeResume(
            @UserMessage("Job Description:\n{jobDescription}\n\nCurrent Resume:\n{resumeContent}\n\nPlease optimize this resume for the job description above.")
            @V("jobDescription") String jobDescription,
            @V("resumeContent") String resumeContent
    );

    /**
     * Analyze a resume against a job description and provide ATS score and improvement suggestions
     */
    @SystemMessage("""
            You are an ATS (Applicant Tracking System) scoring expert.
            Analyze the given resume against the job description and provide:
            1. An ATS compatibility score (0-100)
            2. A brief summary of key improvements made or needed

            Format your response EXACTLY as follows:
            ATS_SCORE: [number]
            IMPROVEMENTS: [brief summary of 2-3 key improvements]

            Be concise and specific.
            """)
    String analyzeResumeATS(
            @UserMessage("Job Description:\n{jobDescription}\n\nResume:\n{resumeContent}\n\nProvide ATS score and improvement summary.")
            @V("jobDescription") String jobDescription,
            @V("resumeContent") String resumeContent
    );
}