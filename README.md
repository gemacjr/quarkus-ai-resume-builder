# Quarkus AI Resume Builder

An intelligent resume optimization API powered by Quarkus and AI (OpenAI GPT-4) that automatically enhances resumes to achieve higher ATS (Applicant Tracking System) scores based on specific job descriptions.

## Features

- **AI-Powered Optimization**: Leverages GPT-4 to intelligently rewrite and optimize resumes
- **ATS Score Analysis**: Provides ATS compatibility scoring and improvement suggestions
- **DOCX Support**: Reads and generates Microsoft Word (.docx) format resumes
- **Job Description Matching**: Tailors resumes to match specific job requirements and keywords
- **RESTful API**: Easy-to-use REST endpoints for integration
- **File Upload**: Multipart form data support for resume uploads

## Technology Stack

- **Quarkus 3.29.0**: Supersonic Subatomic Java Framework
- **LangChain4j**: AI integration framework
- **OpenAI GPT-4**: Large Language Model for content optimization
- **Apache POI**: Document processing for DOCX files
- **Java 21**: Modern Java features

## Prerequisites

- Java 21 or higher
- Maven 3.9+
- OpenAI API Key

## Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd quarkus-ai-resume-builder
   ```

2. **Set your OpenAI API Key**
   ```bash
   export QUARKUS_LANGCHAIN4J_OPENAI_API_KEY=your-openai-api-key-here
   ```

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## API Endpoints

### 1. Optimize Resume (with Download)

Uploads a resume and job description, returns an optimized DOCX file.

**Endpoint:** `POST /api/resume/optimize`

**Content-Type:** `multipart/form-data`

**Parameters:**
- `resumeFile`: DOCX file (required, max 10MB)
- `jobDescription`: Text description of the job (required)

**Response:** Optimized resume as DOCX file download

**Response Headers:**
- `Content-Disposition`: Contains the optimized filename
- `X-ATS-Score`: ATS compatibility score (0-100)
- `X-Improvements`: Summary of improvements made

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/resume/optimize \
  -F "resumeFile=@/path/to/resume.docx" \
  -F "jobDescription=Job Title: Senior Software Engineer
Requirements:
- 5+ years Java experience
- Spring Boot, Microservices
- Cloud platforms (AWS/Azure)
- REST API development" \
  -o optimized_resume.docx
```

### 2. Analyze Resume (without Download)

Analyzes a resume against a job description and returns optimization details in JSON format.

**Endpoint:** `POST /api/resume/analyze`

**Content-Type:** `multipart/form-data`

**Parameters:**
- `resumeFile`: DOCX file (required, max 10MB)
- `jobDescription`: Text description of the job (required)

**Response:** JSON with analysis details

```json
{
  "message": "Resume analyzed successfully",
  "atsScore": "85",
  "improvementSummary": "Added relevant keywords, enhanced technical skills section, quantified achievements",
  "filename": "resume.docx"
}
```

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/resume/analyze \
  -F "resumeFile=@/path/to/resume.docx" \
  -F "jobDescription=Job description text here..."
```

### 3. Health Check

Simple health check endpoint.

**Endpoint:** `GET /api/resume/health`

**Response:** `Resume Builder API is running`

**cURL Example:**
```bash
curl http://localhost:8080/api/resume/health
```

## How It Works

1. **Document Extraction**: The API reads your DOCX resume and extracts all text content
2. **AI Optimization**: GPT-4 analyzes the job description and rewrites your resume to:
   - Match relevant keywords naturally
   - Highlight applicable experience
   - Optimize section headers for ATS compatibility
   - Enhance achievement descriptions
   - Improve overall formatting
3. **ATS Scoring**: The optimized resume is scored for ATS compatibility
4. **Document Generation**: A new DOCX file is created with the optimized content

## Configuration

Key configuration options in `application.properties`:

```properties
# AI Model Configuration
quarkus.langchain4j.openai.chat-model.model-name=gpt-4
quarkus.langchain4j.openai.chat-model.temperature=0.7
quarkus.langchain4j.openai.chat-model.max-tokens=4000

# Timeout for AI operations
quarkus.langchain4j.timeout=120s

# File upload limits
quarkus.http.limits.max-body-size=10M
```

## Packaging and running the application

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/quarkus-ai-resume-builder-1.0.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## Project Structure

```
src/main/java/org/swiftbeard/
├── Bot.java                          # AI service interface with resume optimization methods
├── model/
│   ├── OptimizationResult.java      # Internal DTO for optimization results
│   └── ResumeOptimizationResponse.java  # API response DTO
├── resource/
│   └── ResumeBuilderResource.java   # REST API endpoints
└── service/
    ├── DocumentService.java          # DOCX reading and writing
    └── ResumeOptimizerService.java  # Resume optimization orchestration
```

## Architecture

1. **REST Layer** (`ResumeBuilderResource`): Handles HTTP requests, file uploads, and responses
2. **Service Layer** (`ResumeOptimizerService`): Orchestrates the optimization workflow
3. **Document Processing** (`DocumentService`): Handles DOCX file operations using Apache POI
4. **AI Integration** (`Bot`): LangChain4j interface to OpenAI GPT-4 for intelligent optimization

## Error Handling

The API provides clear error messages for common issues:

- **400 Bad Request**: Invalid input (missing file, invalid format, file too large)
- **500 Internal Server Error**: Processing errors (AI failure, document corruption)

Example error response:
```json
{
  "error": "Only DOCX files are supported. Please upload a .docx file."
}
```

## Testing

You can test the health endpoint to verify the application is running:

```bash
curl http://localhost:8080/api/resume/health
```

## Related Guides

- [LangChain4j OpenAI](https://docs.quarkiverse.io/quarkus-langchain4j/dev/index.html): Basic integration with LangChain4j
- [Quarkus REST](https://quarkus.io/guides/rest): RESTEasy Reactive guide
- [Apache POI](https://poi.apache.org/): Document processing library

## License

This project is licensed under the Apache License 2.0.