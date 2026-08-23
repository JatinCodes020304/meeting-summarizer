import axios from "axios";

// Configure via .env: VITE_API_BASE_URL=http://localhost:8080
const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

const client = axios.create({
  baseURL: BASE_URL,
});

/**
 * Uploads a meeting audio file and returns the fully processed meeting
 * (transcript, summary, key decisions, action items).
 *
 * Backend contract: POST /api/meetings/process (multipart/form-data, field "audio")
 * Returns: Meeting object as described in the shared response shape below.
 */
export async function processMeeting(audioFile) {
  const formData = new FormData();
  formData.append("audio", audioFile);

  const response = await client.post("/api/meetings/process", formData, {
    headers: { "Content-Type": "multipart/form-data" },
  });

  return response.data;
}

/**
 * Fetches all previously processed meetings (history view).
 */
export async function fetchMeetings() {
  const response = await client.get("/api/meetings");
  return response.data;
}

/**
 * Fetches a single meeting by id.
 */
export async function fetchMeetingById(id) {
  const response = await client.get(`/api/meetings/${id}`);
  return response.data;
}
