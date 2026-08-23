export default function KeyDecisions({ decisions }) {
  if (!decisions || decisions.length === 0) return null;

  return (
    <section className="panel">
      <h2 className="panel-title">Key decisions</h2>
      <ul className="decisions-list">
        {decisions.map((decision, index) => (
          <li key={index}>{decision}</li>
        ))}
      </ul>
    </section>
  );
}
