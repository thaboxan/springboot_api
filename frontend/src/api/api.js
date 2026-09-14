import axios from "axios";

const API_BASE_URL = "http://localhost:8080/api";

const client = axios.create({
  baseURL: API_BASE_URL,
});

export function getInvestors() {
  return client.get("/investors").then((res) => res.data);
}

export function getPortfolio(investorId) {
  return client.get(`/investors/${investorId}/portfolio`).then((res) => res.data);
}

export function createWithdrawal(payload) {
  return client.post("/withdrawals", payload).then((res) => res.data);
}

export function getWithdrawals(filters = {}) {
  return client.get("/withdrawals", { params: filters }).then((res) => res.data);
}

export function downloadWithdrawalsCsv(filters = {}) {
  return client
    .get("/reports/withdrawals/csv", { params: filters, responseType: "blob" })
    .then((res) => res.data);
}

/** Extracts a user-friendly message from an Axios error / API error response. */
export function getErrorMessage(error) {
  const data = error?.response?.data;
  if (data?.fieldErrors && Object.keys(data.fieldErrors).length > 0) {
    return Object.values(data.fieldErrors).join(", ");
  }
  if (data?.message) {
    return data.message;
  }
  return error?.message || "An unexpected error occurred";
}
