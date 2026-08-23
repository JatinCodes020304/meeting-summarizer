export default function SummaryView({ summary }) {
  if (!summary) return null;

  return (
    <section className="panel">
      <h2 className="panel-title">Summary</h2>
      <p className="summary-text">{summary}</p>
    </section>
  );
}
