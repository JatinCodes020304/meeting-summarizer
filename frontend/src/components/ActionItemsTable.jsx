export default function ActionItemsTable({ items }) {
  if (!items || items.length === 0) return null;

  return (
    <section className="panel">
      <h2 className="panel-title">Action items</h2>
      <table className="action-table">
        <thead>
          <tr>
            <th>Task</th>
            <th>Person</th>
            <th>Deadline</th>
          </tr>
        </thead>
        <tbody>
          {items.map((item, index) => (
            <tr key={index}>
              <td>{item.task}</td>
              <td className={!item.person ? "muted" : ""}>
                {item.person || "Not specified"}
              </td>
              <td className={!item.deadline ? "muted" : ""}>
                {item.deadline || "Not specified"}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}
