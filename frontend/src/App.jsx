import { useEffect, useState, useCallback } from "react";
import InvestorSelector from "./components/InvestorSelector";
import PortfolioDashboard from "./components/PortfolioDashboard";
import WithdrawalForm from "./components/WithdrawalForm";
import WithdrawalHistory from "./components/WithdrawalHistory";
import { getInvestors, getPortfolio, getWithdrawals, downloadWithdrawalsCsv, getErrorMessage } from "./api/api";
import "./App.css";

function triggerBrowserDownload(blob, filename) {
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = filename;
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
}

function App() {
  const [investors, setInvestors] = useState([]);
  const [selectedInvestorId, setSelectedInvestorId] = useState(null);
  const [portfolioData, setPortfolioData] = useState({ portfolio: null, withdrawals: [] });
  const [loadError, setLoadError] = useState(null);
  const [downloading, setDownloading] = useState(false);

  const { portfolio, withdrawals } = portfolioData;

  // Falls back to the first loaded investor until the user picks one explicitly.
  const effectiveInvestorId = selectedInvestorId ?? investors[0]?.id ?? null;

  useEffect(() => {
    getInvestors()
      .then(setInvestors)
      .catch((err) => setLoadError(getErrorMessage(err)));
  }, []);

  const refreshPortfolioAndHistory = useCallback((investorId) => {
    if (!investorId) return;
    setLoadError(null);
    Promise.all([getPortfolio(investorId), getWithdrawals({ investorId })])
      .then(([portfolio, withdrawals]) => setPortfolioData({ portfolio, withdrawals }))
      .catch((err) => setLoadError(getErrorMessage(err)));
  }, []);

  useEffect(() => {
    refreshPortfolioAndHistory(effectiveInvestorId);
  }, [effectiveInvestorId, refreshPortfolioAndHistory]);

  async function handleDownloadCsv() {
    setDownloading(true);
    try {
      const blob = await downloadWithdrawalsCsv({ investorId: effectiveInvestorId });
      triggerBrowserDownload(blob, `withdrawal-statement-investor-${effectiveInvestorId}.csv`);
    } catch (err) {
      setLoadError(getErrorMessage(err));
    } finally {
      setDownloading(false);
    }
  }

  return (
    <div className="app">
      <header className="app-header">
        <h1>Enviro365 Investments</h1>
        <p>Withdrawal Notice Management</p>
      </header>

      <main className="app-main">
        <InvestorSelector
          investors={investors}
          selectedInvestorId={effectiveInvestorId}
          onSelect={setSelectedInvestorId}
        />

        {loadError && <p className="form-message error">{loadError}</p>}

        <section className="section">
          <PortfolioDashboard portfolio={portfolio} />
        </section>

        <section className="section">
          <WithdrawalForm
            portfolio={portfolio}
            onWithdrawalCreated={() => refreshPortfolioAndHistory(effectiveInvestorId)}
          />
        </section>

        <section className="section">
          <WithdrawalHistory
            withdrawals={withdrawals}
            onDownloadCsv={handleDownloadCsv}
            downloading={downloading}
          />
        </section>
      </main>
    </div>
  );
}

export default App
