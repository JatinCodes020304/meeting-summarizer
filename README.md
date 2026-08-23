# Meeting Summarizer

Upload a meeting recording, get back a transcript, an AI-generated summary,
key decisions, and action items — automatically.

## 1. Overview

This app takes a meeting audio file and runs it through a simple pipeline:

```
Audio file
   → Spring Boot backend
   → Deepgram (speech-to-text)
   → Transcript
   → Google Gemini (analysis)
   → Summary + Key Decisions + Action Items
   → Saved to MySQL
   → Shown in the React frontend
```

## 2. Features

- Upload a meeting audio file (MP3, WAV, M4A, MP4)
- Automatic transcription via Deepgram
- AI-generated summary, key decisions, and action items via Google Gemini
- Action items include task, responsible person, and deadline — only when
  the transcript actually states them (nothing is invented)
- Results are saved to MySQL and viewable later
- Clear error messages if a step fails (bad file, API failure, empty transcript, etc.)

## 3. Technology stack

| Layer     | Technology                     |
|-----------|---------------------------------|
| Frontend  | React + Vite                   |
| Backend   | Java 21 + Spring Boot 3         |
| Database  | MySQL 8                        |
| ASR       | Deepgram API                    |
| LLM       | Google Gemini API                |
| Dev tools | Git, GitHub, Postman, Docker (for MySQL) |

## 4. System architecture

```
backend/
└── src/main/java/com/meetingsummarizer/backend/
    ├── controller/   → REST endpoints (HTTP in/out)
    ├── service/      → business logic (Deepgram call, Gemini call, orchestration)
    ├── repository/   → database access (Spring Data JPA)
    ├── model/        → the Meeting database entity
    ├── dto/          → request/response shapes sent to the frontend
    ├── config/       → CORS + HTTP client setup
    └── exception/    → custom errors + a global handler that turns
                         failures into clean JSON messages
```

## 5. Project structure

```
meeting-summarizer/
├── backend/     Spring Boot API (Java)
├── frontend/    React + Vite UI
├── docker-compose.yml   one-command local MySQL
└── README.md    you are here
```

## 6. Prerequisites

Install these on your own computer first:

- **Java 21** (or newer) — [adoptium.net](https://adoptium.net)
- **IntelliJ IDEA Community Edition** (free) — [jetbrains.com/idea/download](https://www.jetbrains.com/idea/download/)
- **Node.js 18+** — [nodejs.org](https://nodejs.org)
- **Docker Desktop** (for MySQL) — [docker.com/products/docker-desktop](https://www.docker.com/products/docker-desktop/)
  - Don't want Docker? You can install MySQL directly instead — see section 9.
- A **Deepgram API key** (free, no credit card) — [console.deepgram.com](https://console.deepgram.com)
- A **Google Gemini API key** — [aistudio.google.com](https://aistudio.google.com)

## 7. Running the backend

1. Start MySQL:
   ```
   docker compose up -d
   ```
2. Open the `backend` folder in IntelliJ (File → Open). It will download the
   required libraries automatically the first time (needs internet).
3. Set your API keys as environment variables before running. Easiest way
   in IntelliJ:
   - Click the run configuration dropdown (top right) → **Edit Configurations**
   - Select `BackendApplication` → **Environment variables** → add:
     ```
     DEEPGRAM_API_KEY=your-deepgram-key
     GEMINI_API_KEY=AIza...
     ```
   - Click OK
4. Run `BackendApplication.java` (green ▶ arrow next to `main`).
5. Confirm it's working: open `http://localhost:8080/api/health` in a
   browser — you should see `{"status":"ok"}`.

See `backend/.env.example` for the full list of variables the backend reads.

## 8. Running the frontend

```
cd frontend
npm install
npm run dev
```

Open the URL it prints (usually `http://localhost:5173`).

If your backend runs somewhere other than `http://localhost:8080`, copy
`frontend/.env.example` to `frontend/.env` and update `VITE_API_BASE_URL`.

## 9. Database setup

**Option A — Docker (recommended):**
```
docker compose up -d
```
This creates a `meeting_summarizer` database automatically, matching the
backend's default settings — no extra steps needed.

**Option B — MySQL already installed locally:**
Create the database manually:
```sql
CREATE DATABASE meeting_summarizer;
```
Then set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` environment variables to
match your local setup (see `backend/.env.example`).

The `meetings` table itself is created automatically by Spring Boot/Hibernate
the first time the backend starts — no manual SQL needed beyond creating
the database itself.

## 10. Environment variables

| Variable | Used by | Example |
|---|---|---|
| `DEEPGRAM_API_KEY` | Deepgram transcription | `xxxxxxxx...` |
| `GEMINI_API_KEY` | Gemini analysis | `AIza...` |
| `DB_URL` | MySQL connection | `jdbc:mysql://localhost:3306/meeting_summarizer` |
| `DB_USERNAME` | MySQL connection | `root` |
| `DB_PASSWORD` | MySQL connection | `root` |
| `VITE_API_BASE_URL` (frontend) | Where the frontend sends requests | `http://localhost:8080` |

None of these are committed to Git — see `.env.example` files for reference.

## 11. API endpoints

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/meetings/process` | Upload audio, run the full pipeline, return the result |
| `GET`  | `/api/meetings` | List all previously processed meetings |
| `GET`  | `/api/meetings/{id}` | Get one meeting's full detail |
| `GET`  | `/api/health` | Health check |

`POST /api/meetings/process` expects `multipart/form-data` with a field
named `audio` containing the file.

## 12. Example output

```json
{
  "id": 1,
  "filename": "team-sync.mp3",
  "transcript": "John: We need to complete the backend API by Friday...",
  "summary": "The team discussed backend development, documentation, and deployment...",
  "keyDecisions": [
    "Application will be deployed using AWS.",
    "Backend API should be completed by Friday."
  ],
  "actionItems": [
    { "task": "Complete backend API", "person": "John", "deadline": "Friday" },
    { "task": "Prepare documentation", "person": "Sarah", "deadline": null }
  ],
  "createdAt": "2026-08-23T10:15:00"
}
```

## 13. How the ASR + LLM pipeline works

1. The React frontend uploads the audio file to `POST /api/meetings/process`.
2. The backend forwards the audio to the Deepgram API and receives a
   plain-text transcript back.
3. The backend sends that transcript to Google Gemini with a strict prompt
   instructing it to return summary, key decisions, and action items as
   JSON — and to never invent information not present in the transcript.
4. The backend parses that JSON, saves everything to MySQL, and returns
   the structured result to the frontend for display.

## 14. Notes

- No authentication/user accounts — out of scope for this assignment.
- No real-time transcription — audio is processed as a single request.
- Kept deliberately simple per the assignment's evaluation focus:
  transcription accuracy, summary quality, prompt effectiveness, and
  clean code structure.
