 # Meeting Summarizer — AI-Powered Meeting Intelligence

Meeting Summarizer converts recorded meetings into structured, searchable information.

Upload an audio recording and the application generates a transcript, meeting summary, key decisions, and actionable tasks using speech recognition and generative AI.

**GitHub:** https://github.com/JatinCodes020304/meeting-summarizer

## Overview

Meeting recordings often contain important decisions, responsibilities, and deadlines that are difficult to track manually.

Meeting Summarizer automates this process through a backend pipeline combining speech-to-text transcription and LLM-based analysis.

The system transforms unstructured audio into structured meeting information that can be stored and reviewed later.

## Features

- **Audio Upload:** Upload MP3, WAV, M4A, and MP4 recordings.
- **Speech-to-Text:** Uses Deepgram to convert audio into text.
- **AI Summarization:** Uses Google Gemini to generate concise meeting summaries.
- **Key Decisions:** Extracts important decisions from the transcript.
- **Action Items:** Identifies tasks, responsible people, and deadlines when explicitly stated.
- **Persistent Storage:** Saves processed meetings in MySQL.
- **Meeting History:** Retrieve previously processed meetings.
- **Error Handling:** Returns readable errors for invalid files, failed API requests, and empty transcripts.

The application instructs the AI to avoid inventing information that is not present in the transcript.

## Processing Pipeline

```text
             Audio Upload
                  |
                  v
            React Frontend
                  |
                  v
          Spring Boot Backend
                  |
                  v
           Deepgram API
                  |
                  v
             Transcript
                  |
                  v
            Gemini API
                  |
                  v
        Structured AI Output
         /        |        \
        v         v         v
     Summary  Decisions  Action Items
                  |
                  v
               MySQL
                  |
                  v
          React Results UI
```

## Technology Stack

| Layer | Technology |
|---|---|
| Frontend | React, Vite |
| Backend | Java 21, Spring Boot 3 |
| Database | MySQL 8 |
| ORM | Spring Data JPA |
| Speech Recognition | Deepgram API |
| LLM | Google Gemini API |
| Containerization | Docker |
| Development Tools | Git, GitHub, Postman, IntelliJ IDEA |

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/meetings/process` | Upload and process a meeting recording |
| GET | `/api/meetings` | Retrieve processed meetings |
| GET | `/api/meetings/{id}` | Retrieve one meeting |
| GET | `/api/health` | Health check |

The processing endpoint accepts `multipart/form-data` with a field named `audio`.

## Example Output

```json
{
  "id": 1,
  "filename": "team-sync.mp3",
  "transcript": "The team discussed backend development...",
  "summary": "The team reviewed backend progress and upcoming tasks.",
  "keyDecisions": [
    "The backend API should be completed by Friday."
  ],
  "actionItems": [
    {
      "task": "Complete backend API",
      "person": "John",
      "deadline": "Friday"
    }
  ],
  "createdAt": "2026-08-23T10:15:00"
}
```

The example is illustrative; actual results depend on the uploaded recording.

## Backend Architecture

```text
backend/
└── src/main/java/com/meetingsummarizer/backend/
    ├── controller/
    ├── service/
    ├── repository/
    ├── model/
    ├── dto/
    ├── config/
    └── exception/
```

Responsibilities:

- **Controller:** Handles HTTP requests and responses.
- **Service:** Coordinates transcription, AI analysis, and business logic.
- **Repository:** Handles database operations.
- **Model:** Defines persisted meeting data.
- **DTO:** Defines request and response structures.
- **Config:** Configures application integrations.
- **Exception:** Handles errors and produces consistent API responses.

## How the AI Pipeline Works

1. The frontend uploads a meeting recording.
2. The backend forwards the audio to Deepgram.
3. Deepgram returns a transcript.
4. The backend sends the transcript to Gemini.
5. Gemini generates structured JSON containing the summary, key decisions, and action items.
6. The backend parses the response and persists the meeting in MySQL.
7. The frontend displays the generated results.

The prompt instructs Gemini not to invent action items, responsible people, or deadlines that are not supported by the transcript.

## Local Development

### Requirements

- Java 21 or newer
- Maven
- Node.js 18 or newer
- Docker Desktop or local MySQL
- Deepgram API key
- Google Gemini API key

### 1. Clone the Repository

```bash
git clone https://github.com/JatinCodes020304/meeting-summarizer.git
cd meeting-summarizer
```

### 2. Start MySQL

```bash
docker compose up -d
```

### 3. Configure API Keys

Set the following environment variables for the backend:

```text
DEEPGRAM_API_KEY=your_deepgram_key
GEMINI_API_KEY=your_gemini_key
```

Also configure database variables if your local configuration differs from the defaults:

```text
DB_URL
DB_USERNAME
DB_PASSWORD
```

Refer to `backend/.env.example` for the full configuration.

Never commit real API keys or passwords.

### 4. Start the Backend

Open the backend folder in IntelliJ IDEA and run:

```text
BackendApplication.java
```

The default health endpoint is:

```text
http://localhost:8080/api/health
```

### 5. Start the Frontend

```bash
cd frontend
npm install
npm run dev
```

Open the frontend URL printed by Vite, usually:

```text
http://localhost:5173
```

If the backend uses a different address, configure `VITE_API_BASE_URL` in the frontend environment file.

## Database

The application uses MySQL 8.

Docker Compose starts a `meeting_summarizer` database using the project's default configuration.

The `meetings` table is created automatically by Spring Boot and Hibernate when the backend starts.

## Testing and Verification

The README does not currently document a verified test count.

Recommended verification before presenting the project:

- Test successful audio uploads.
- Test invalid file formats.
- Test Deepgram API failures.
- Test Gemini API failures.
- Test malformed AI responses.
- Test empty transcripts.
- Test persistence and retrieval of processed meetings.
- Test frontend handling of failed processing requests.

## Current Limitations

- No authentication or user accounts.
- No real-time transcription.
- Audio is processed as a single request.
- Processing depends on external Deepgram and Gemini services.
- AI output quality depends on audio clarity and transcription accuracy.

## Future Improvements

- Speaker identification and diarization.
- Background processing for long recordings.
- Real-time meeting transcription.
- User authentication and meeting ownership.
- Search across previously processed meetings.
- Better transcript confidence and error handling.
- Export summaries to PDF or Markdown.
- More comprehensive automated tests.

## AI Usage Disclosure

Google Gemini is used for meeting analysis and structured output generation. Deepgram provides speech-to-text transcription.

The application uses a structured processing pipeline to transform meeting audio into summaries, decisions, and action items.
