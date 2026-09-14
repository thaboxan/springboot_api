const currencyFormatter = new Intl.NumberFormat("en-ZA", {
  style: "currency",
  currency: "ZAR",
});

export default function WithdrawalHistory({ withdrawals, onDownloadCsv, downloading }) {
  return (
    <div className="withdrawal-history">
      <div className="withdrawal-history-header">
        <h3>Withdrawal History</h3>
        <button onClick={onDownloadCsv} disabled={downloading || withdrawals.length === 0}>
          {downloading ? "Preparing..." : "Download CSV"}
        </button>
      </div>

      {withdrawals.length === 0 ? (
        <p className="empty-state">No withdrawals yet for this investor.</p>
      ) : (
        <table className="withdrawals-table">
          <thead>
            <tr>
              <th>Date</th>
              <th>Product</th>
              <th>Amount</th>
              <th>Balance Before</th>
              <th>Balance After</th>
              <th>Status</th>
              <th>Notes</th>
            </tr>
          </thead>
          <tbody>
            {withdrawals.map((w) => (
              <tr key={w.id}>
                <td>{new Date(w.requestDate).toLocaleString()}</td>
                <td>{w.productName}</td>
                <td>{currencyFormatter.format(w.amount)}</td>
                <td>{currencyFormatter.format(w.balanceBefore)}</td>
                <td>{currencyFormatter.format(w.balanceAfter)}</td>
                <td>
                  <span className={`status-badge status-${w.status.toLowerCase()}`}>{w.status}</span>
                </td>
                <td>{w.notes || "-"}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
