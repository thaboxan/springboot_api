import { useState } from "react";
import { createWithdrawal, getErrorMessage } from "../api/api";

export default function WithdrawalForm({ portfolio, onWithdrawalCreated }) {
  const [productId, setProductId] = useState("");
  const [amount, setAmount] = useState("");
  const [notes, setNotes] = useState("");
  const [validationError, setValidationError] = useState(null);
  const [serverError, setServerError] = useState(null);
  const [successMessage, setSuccessMessage] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  if (!portfolio) {
    return <p className="empty-state">Select an investor to submit a withdrawal.</p>;
  }

  const selectedProduct = portfolio.products.find((p) => String(p.id) === String(productId));

  function validate(product, amountValue) {
    if (!product) {
      return "Please select a product.";
    }
    if (!amountValue || Number.isNaN(amountValue) || amountValue <= 0) {
      return "Please enter a withdrawal amount greater than zero.";
    }
    if (product.retirementProduct && portfolio.investor.age <= 65) {
      return `Retirement withdrawals are only allowed for investors older than 65 (current age: ${portfolio.investor.age}).`;
    }
    if (amountValue > product.balance) {
      return `Withdrawal amount exceeds the available balance of ${product.balance.toFixed(2)}.`;
    }
    const maxAllowed = product.balance * 0.9;
    if (amountValue > maxAllowed) {
      return `Withdrawal amount exceeds the maximum allowed of 90% of balance (${maxAllowed.toFixed(2)}).`;
    }
    return null;
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setServerError(null);
    setSuccessMessage(null);

    const amountValue = parseFloat(amount);
    const error = validate(selectedProduct, amountValue);
    if (error) {
      setValidationError(error);
      return;
    }
    setValidationError(null);
    setSubmitting(true);

    try {
      const response = await createWithdrawal({
        productId: selectedProduct.id,
        amount: amountValue,
        notes: notes || null,
      });
      setSuccessMessage(`Withdrawal of ${amountValue.toFixed(2)} approved. New balance: ${response.balanceAfter.toFixed(2)}.`);
      setAmount("");
      setNotes("");
      onWithdrawalCreated?.();
    } catch (err) {
      setServerError(getErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <form className="withdrawal-form" onSubmit={handleSubmit}>
      <h3>Submit a Withdrawal</h3>

      <div className="form-row">
        <label htmlFor="product-select">Product</label>
        <select
          id="product-select"
          value={productId}
          onChange={(e) => setProductId(e.target.value)}
        >
          <option value="" disabled>
            Select a product
          </option>
          {portfolio.products.map((product) => (
            <option key={product.id} value={product.id}>
              {product.productName} (balance: {product.balance.toFixed(2)})
            </option>
          ))}
        </select>
      </div>

      <div className="form-row">
        <label htmlFor="amount-input">Amount</label>
        <input
          id="amount-input"
          type="number"
          min="0.01"
          step="0.01"
          value={amount}
          onChange={(e) => setAmount(e.target.value)}
          placeholder="0.00"
        />
      </div>

      <div className="form-row">
        <label htmlFor="notes-input">Notes (optional)</label>
        <input
          id="notes-input"
          type="text"
          value={notes}
          onChange={(e) => setNotes(e.target.value)}
        />
      </div>

      {validationError && <p className="form-message error">{validationError}</p>}
      {serverError && <p className="form-message error">{serverError}</p>}
      {successMessage && <p className="form-message success">{successMessage}</p>}

      <button type="submit" disabled={submitting}>
        {submitting ? "Submitting..." : "Submit Withdrawal"}
      </button>
    </form>
  );
}
