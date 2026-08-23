/**
 * Expected shape of a processed Meeting object returned by the backend.
 * This is the contract the frontend is built against — keep it in sync
 * with the backend DTO (see backend/.../dto/MeetingResponse.java).
 *
 * {
 *   id: number,
 *   filename: string,
 *   transcript: string,
 *   summary: string,
 *   keyDecisions: string[],
 *   actionItems: [
 *     {
 *       task: string,
 *       person: string | null,   // null/absent if not mentioned in transcript
 *       deadline: string | null  // null/absent if not mentioned in transcript
 *     }
 *   ],
 *   createdAt: string // ISO timestamp
 * }
 */
export const EMPTY_MEETING = {
  id: null,
  filename: "",
  transcript: "",
  summary: "",
  keyDecisions: [],
  actionItems: [],
  createdAt: null,
};
