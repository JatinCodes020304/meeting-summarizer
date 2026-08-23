import { useState } from "react";
import UploadPanel from "./components/UploadPanel";
import ProcessingSteps from "./components/ProcessingSteps";
import ErrorBanner from "./components/ErrorBanner";
import TranscriptView from "./components/TranscriptView";
import SummaryView from "./components/SummaryView";
import KeyDecisions from "./components/KeyDecisions";
import ActionItemsTable from "./components/ActionItemsTable";
import { processMeeting } from "./api/meetingApi";
import { EMPTY_MEETING } from "./api/meetingShape";

const MAX_FILE_SIZE_MB = 100;
const ACCEPTED_EXTENSIONS = [".mp3", ".wav", ".m4a", ".mp4"];

// The backend call is a single synchronous request, so these intermediate
// steps are shown as a best-effort visual progression rather than being
// driven by real server push events (out of scope — see Phase 0 scope freeze).
const STEP_SEQUENCE = ["uploading", "transcribing", "summarizing", "saving"];
const STEP_DELAY_MS = 900;

export default function App() {
  const [status, setStatus] = useState("idle"); // idle | processing | done | error
  const [currentStep, setCurrentStep] = useState(null);
  const [meeting, setMeeting] = useState(EMPTY_MEETING);
  const [errorMessage, setErrorMessage] = useState(null);

  function validateFile(file) {
    if (!file) return "Please choose an audio file before generating a summary.";

    const hasValidExtension = ACCEPTED_EXTENSIONS.some((ext) =>
      file.name.toLowerCase().endsWith(ext)
    );
    if (!hasValidExtension) {
      return `Unsupported file type. Please upload one of: ${ACCEPTED_EXTENSIONS.join(", ")}`;
    }

    const sizeMb = file.size / (1024 * 1024);
    if (sizeMb > MAX_FILE_SIZE_MB) {
      return `File is too large (${sizeMb.toFixed(1)} MB). Maximum size is ${MAX_FILE_SIZE_MB} MB.`;
    }

    return null;
  }

  async function handleSubmit(file) {
    const validationError = validateFile(file);
    if (validationError) {
      setErrorMessage(validationError);
      return;
    }

    setErrorMessage(null);
    setStatus("processing");
    setMeeting(EMPTY_MEETING);

    let stepTimer = advanceStepsVisually();

    try {
      const result = await processMeeting(file);
      clearInterval(stepTimer);

      if (!result?.transcript) {
        setStatus("error");
        setErrorMessage(
          "Transcription came back empty. Please try a clearer recording."
        );
        return;
      }

      setMeeting(result);
      setStatus("done");
    } catch (err) {
      clearInterval(stepTimer);
      setStatus("error");
      setErrorMessage(resolveErrorMessage(err));
    } finally {
      setCurrentStep(null);
    }
  }

  function advanceStepsVisually() {
    let index = 0;
    setCurrentStep(STEP_SEQUENCE[0]);
    return setInterval(() => {
      index = Math.min(index + 1, STEP_SEQUENCE.length - 1);
      setCurrentStep(STEP_SEQUENCE[index]);
    }, STEP_DELAY_MS);
  }

  function resolveErrorMessage(err) {
    const backendMessage = err?.response?.data?.message;
    if (backendMessage) return backendMessage;

    if (err?.response?.status === 413) {
      return "The audio file is too large for the server to process.";
    }
    if (err?.response?.status >= 500) {
      return "Something went wrong while processing the meeting. Please try again.";
    }
    if (err?.code === "ERR_NETWORK") {
      return "Could not reach the server. Please check your connection and try again.";
    }
    return "Something went wrong. Please try again.";
  }

  function handleReset() {
    setStatus("idle");
    setMeeting(EMPTY_MEETING);
    setErrorMessage(null);
  }

  return (
    <div className="page">
      <header className="page-header">
        <h1>Meeting Summarizer</h1>
        <p className="page-subtitle">
          Turn a recorded meeting into a transcript, summary, and action items.
        </p>
      </header>

      <main className="page-main">
        <ErrorBanner message={errorMessage} onDismiss={() => setErrorMessage(null)} />

        <UploadPanel onSubmit={handleSubmit} disabled={status === "processing"} />

        {status === "processing" && <ProcessingSteps currentStep={currentStep} />}

        {status === "done" && (
          <>
            <TranscriptView transcript={meeting.transcript} />
            <SummaryView summary={meeting.summary} />
            <KeyDecisions decisions={meeting.keyDecisions} />
            <ActionItemsTable items={meeting.actionItems} />
            <button className="btn-secondary" onClick={handleReset}>
              Summarize another meeting
            </button>
          </>
        )}
      </main>
    </div>
  );
}
