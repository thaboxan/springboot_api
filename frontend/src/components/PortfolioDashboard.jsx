const currencyFormatter = new Intl.NumberFormat("en-ZA", {
  style: "currency",
  currency: "ZAR",
});

export default function PortfolioDashboard({ portfolio }) {
  if (!portfolio) {
    return <p className="empty-state">Select an investor to view their portfolio.</p>;
  }

  const { investor, products } = portfolio;
  const totalBalance = products.reduce((sum, p) => sum + p.balance, 0);

  return (
    <div className="portfolio-dashboard">
      <div className="investor-summary">
        <h2>{investor.fullName}</h2>
        <p>
          {investor.email} &middot; Age {investor.age} &middot; DOB {investor.dateOfBirth}
        </p>
        <p className="total-balance">Total balance: {currencyFormatter.format(totalBalance)}</p>
      </div>

      <table className="products-table">
        <thead>
          <tr>
            <th>Product</th>
            <th>Type</th>
            <th>Retirement Product</th>
            <th>Balance</th>
          </tr>
        </thead>
        <tbody>
          {products.map((product) => (
            <tr key={product.id}>
              <td>{product.productName}</td>
              <td>{product.productType.replaceAll("_", " ")}</td>
              <td>{product.retirementProduct ? "Yes" : "No"}</td>
              <td>{currencyFormatter.format(product.balance)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
