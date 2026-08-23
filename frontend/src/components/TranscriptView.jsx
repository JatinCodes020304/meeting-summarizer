export default function TranscriptView({ transcript }) {
  if (!transcript) return null;

  return (
    <section className="panel">
      <h2 className="panel-title">Transcript</h2>
      <pre className="transcript-box mono">{transcript}</pre>
    </section>
  );
}
