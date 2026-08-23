const STEPS = [
  { key: "uploading", label: "Uploading audio" },
  { key: "transcribing", label: "Transcribing meeting" },
  { key: "summarizing", label: "Generating AI summary" },
  { key: "saving", label: "Saving results" },
];

export default function ProcessingSteps({ currentStep }) {
  const currentIndex = STEPS.findIndex((s) => s.key === currentStep);

  return (
    <section className="panel">
      <h2 className="panel-title">Processing</h2>
      <ol className="steps">
        {STEPS.map((step, index) => {
          let state = "pending";
          if (index < currentIndex) state = "done";
          if (index === currentIndex) state = "active";

          return (
            <li key={step.key} className={`step step-${state}`}>
              <span className="step-marker" aria-hidden="true">
                {state === "done" ? "✓" : index + 1}
              </span>
              <span className="step-label">{step.label}</span>
            </li>
          );
        })}
      </ol>
    </section>
  );
}
