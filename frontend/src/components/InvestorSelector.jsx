export default function InvestorSelector({ investors, selectedInvestorId, onSelect }) {
  return (
    <div className="investor-selector">
      <label htmlFor="investor-select">Investor:</label>
      <select
        id="investor-select"
        value={selectedInvestorId ?? ""}
        onChange={(e) => onSelect(Number(e.target.value))}
      >
        <option value="" disabled>
          Select an investor
        </option>
        {investors.map((investor) => (
          <option key={investor.id} value={investor.id}>
            {investor.fullName} (age {investor.age})
          </option>
        ))}
      </select>
    </div>
  );
}
