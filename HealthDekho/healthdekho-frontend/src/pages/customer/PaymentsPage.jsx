
import { useEffect, useMemo, useState } from "react";
import {
  Search, FileText, Wallet, CalendarDays, CheckCircle2,
  Clock3, AlertCircle, RefreshCw, History, CreditCard,
  ReceiptText, X, UserRound, ShieldCheck, ArrowRight
} from "lucide-react";

import api from "../../services/api";
import "./PaymentsPage.css";

const formatCurrency = (amount) =>
  new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    minimumFractionDigits: 2,
  }).format(Number(amount ?? 0));

const formatDate = (date) => {
  if (!date) return "—";
  return new Date(`${date}T00:00:00`).toLocaleDateString("en-IN", {
    day: "2-digit",
    month: "short",
    year: "numeric",
  });
};

const getStatusClass = (status) => {
  switch (status) {
    case "PAID": return "paid";
    case "PENDING": return "pending";
    case "PARTIALLY_PAID": return "partial";
    case "OVERDUE": return "overdue";
    default: return "";
  }
};

const getStatusIcon = (status) => {
  switch (status) {
    case "PAID": return <CheckCircle2 size={14} />;
    case "OVERDUE": return <AlertCircle size={14} />;
    case "PARTIALLY_PAID": return <RefreshCw size={14} />;
    default: return <Clock3 size={14} />;
  }
};

function PaymentsPage() {
  const [policyIdentifier, setPolicyIdentifier] = useState("");
  const [policy, setPolicy] = useState(null);
  const [installments, setInstallments] = useState([]);
  const [paymentHistory, setPaymentHistory] = useState([]);
  const [selectedInstallmentIds, setSelectedInstallmentIds] = useState([]);
  const [activeTab, setActiveTab] = useState("policy");

  const [myPolicies, setMyPolicies] = useState([]);
  const [showPolicySuggestions, setShowPolicySuggestions] = useState(false);
  const [policySuggestionsLoading, setPolicySuggestionsLoading] = useState(false);
  const [policySuggestionsError, setPolicySuggestionsError] = useState("");

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const [showPaymentModal, setShowPaymentModal] = useState(false);
  const [paymentAmount, setPaymentAmount] = useState("");
  const [transactionReference, setTransactionReference] = useState("");
  const [paymentMethod, setPaymentMethod] = useState("");
  const [processingPayment, setProcessingPayment] = useState(false);
  const [paymentSuccess, setPaymentSuccess] = useState("");
  const [paymentResult, setPaymentResult] = useState([]);

  // Load the logged-in customer's policies for autocomplete.
  useEffect(() => {
    const fetchMyPolicies = async () => {
      setPolicySuggestionsLoading(true);
      try {
        const response = await api.get("/customer/policies/my-policies");
        setMyPolicies(Array.isArray(response.data) ? response.data : []);
      } catch (err) {
        setPolicySuggestionsError(
          err.response?.data?.message || "Unable to load your policies."
        );
      } finally {
        setPolicySuggestionsLoading(false);
      }
    };

    fetchMyPolicies();
  }, []);

  const filteredPolicySuggestions = useMemo(() => {
    const searchText = policyIdentifier.trim().toLowerCase();

    return myPolicies.filter((item) =>
      (item.policyIdentifier || "").toLowerCase().includes(searchText) ||
      (item.policyName || "").toLowerCase().includes(searchText)
    );
  }, [myPolicies, policyIdentifier]);

  const selectedInstallments = installments.filter((item) =>
    selectedInstallmentIds.includes(item.installmentId)
  );

  const selectedOutstandingAmount = selectedInstallments.reduce(
    (total, item) => total + Number(item.remainingAmount ?? 0),
    0
  );

  const selectedOverduePenalty = selectedInstallments.reduce(
    (total, item) => total + Number(item.overduePenalty ?? 0),
    0
  );

  const selectedTotalPayable = selectedInstallments.reduce(
    (total, item) => total + Number(item.totalPayable ?? 0),
    0
  );

  const totalPenaltyCollected = paymentResult.reduce(
    (total, item) => total + Number(item.penaltyAmount ?? 0),
    0
  );

  const totalPremiumCollected = paymentResult.reduce(
    (total, item) => total + Number(item.amountPaid ?? 0),
    0
  );

  const handlePolicySuggestionSelect = (identifier) => {
    setPolicyIdentifier(identifier);
    setShowPolicySuggestions(false);
    setError("");
  };

  // Search and load the selected policy.
  const handleSearch = async (event) => {
    event.preventDefault();

    const identifier = policyIdentifier.trim();

    if (!identifier) {
      setError("Please enter your policy identifier.");
      return;
    }

    setLoading(true);
    setError("");
    setPolicy(null);
    setInstallments([]);
    setPaymentHistory([]);
    setSelectedInstallmentIds([]);
    setPaymentSuccess("");
    setPaymentResult([]);
    setShowPolicySuggestions(false);

    try {
      const encoded = encodeURIComponent(identifier);

      const [policyResponse, installmentResponse, historyResponse] =
        await Promise.all([
          api.get(`/customer/policies/${encoded}/payment-overview`),
          api.get(`/customer/payments/policies/${encoded}/installments`),
          api.get(`/customer/payments/policies/${encoded}/history`),
        ]);

      setPolicy(policyResponse.data);
      setInstallments(installmentResponse.data);
      setPaymentHistory(historyResponse.data);
      setActiveTab("policy");
    } catch (err) {
      if (err.response?.status === 404) {
        setError("Policy not found. Please check your policy identifier.");
      } else if (err.response?.status === 401) {
        setError("Your session has expired. Please log in again.");
      } else {
        setError(
          err.response?.data?.message ||
          "Unable to retrieve policy details. Please try again."
        );
      }
    } finally {
      setLoading(false);
    }
  };

  const handleInstallmentSelection = (id, checked) => {
    setSelectedInstallmentIds(checked ? [id] : []);

    setPaymentSuccess("");
    setPaymentResult([]);
  };

  const openPaymentModal = () => {
    if (!selectedInstallmentIds.length) {
      setError("Please select one eligible installment.");
      return;
    }

    setError("");
    setPaymentAmount(selectedOutstandingAmount.toFixed(2));
    setTransactionReference("");
    setPaymentMethod("");
    setShowPaymentModal(true);
  };

  // Process payment using the existing backend endpoint.
  const handlePaymentSubmit = async (event) => {
    event.preventDefault();
    setError("");
    setPaymentSuccess("");
    setPaymentResult([]);

    if (!selectedInstallmentIds.length) {
      setError("Please select one installment per payment transaction.");
      return;
    }

    const amount = Number(paymentAmount);

    if (!Number.isFinite(amount) || amount <= 0) {
      setError("Enter a valid premium payment amount.");
      return;
    }

    if (!Number.isInteger(amount * 100)) {
      setError("Payment amount cannot have more than two decimal places.");
      return;
    }

    if (amount > selectedOutstandingAmount + 0.000001) {
      setError("Payment cannot exceed the selected installments' outstanding premium.");
      return;
    }

    if (!transactionReference.trim()) {
      setError("Transaction reference is required.");
      return;
    }

    if (!paymentMethod) {
      setError("Please select a payment method.");
      return;
    }

    setProcessingPayment(true);

    const encoded = encodeURIComponent(policy.policyIdentifier);

    try {
      const response = await api.post(
        `/customer/payments/policies/${encoded}/process`,
        {
          installmentIds: selectedInstallmentIds,
          amountPaid: amount,
          transactionReference: transactionReference.trim(),
          paymentMethod,
        }
      );

      setPaymentResult(Array.isArray(response.data) ? response.data : []);
      setPaymentSuccess("Your premium payment was processed successfully.");
      setSelectedInstallmentIds([]);
      setShowPaymentModal(false);
      setActiveTab("history");

      setPaymentAmount("");
      setTransactionReference("");
      setPaymentMethod("");

      // Refresh policy, installments and payment history.
      const [policyResponse, installmentResponse, historyResponse] =
        await Promise.all([
          api.get(`/customer/policies/${encoded}/payment-overview`),
          api.get(`/customer/payments/policies/${encoded}/installments`),
          api.get(`/customer/payments/policies/${encoded}/history`),
        ]);

      setPolicy(policyResponse.data);
      setInstallments(installmentResponse.data);
      setPaymentHistory(historyResponse.data);

    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to process or refresh your payment information. Please check your payment status before retrying."
      );
    } finally {
      setProcessingPayment(false);
    }
  };

  return (
    <div className="payments-page">

      {/* Page heading */}
      <div className="payments-heading">
        <div>
          <span className="payments-eyebrow">INSURANCE MANAGEMENT</span>
          <h1>Premium Payments</h1>
          <p>Manage your policy, installments and premium transactions.</p>
        </div>

        <div className="payments-heading-icon">
          <Wallet size={27} />
        </div>
      </div>

      {/* Policy search */}
      <section className="payment-search-card">
        <div className="payment-search-title">
          <div className="payment-search-icon">
            <Search size={20} />
          </div>

          <div>
            <h2>Find Your Policy</h2>
            <p>Select one of your registered policies or enter its identifier.</p>
          </div>
        </div>

        <form className="payment-search-form" onSubmit={handleSearch}>
          <div className="payment-policy-autocomplete">
            <input
              type="text"
              value={policyIdentifier}
              onChange={(event) => {
                setPolicyIdentifier(event.target.value);
                setShowPolicySuggestions(true);
                setError("");
              }}
              onFocus={() => setShowPolicySuggestions(true)}
              onBlur={() =>
                setTimeout(() => setShowPolicySuggestions(false), 150)
              }
              placeholder="Enter or select your policy identifier"
              aria-label="Policy identifier"
              autoComplete="off"
            />

            {showPolicySuggestions && (
              <div className="payment-policy-suggestions">
                <div className="payment-suggestions-heading">
                  <span>Your Policies</span>
                  <span>{myPolicies.length} available</span>
                </div>

                {policySuggestionsLoading ? (
                  <div className="payment-suggestions-message">
                    <RefreshCw size={16} className="payments-spin" />
                    Loading your policies...
                  </div>
                ) : policySuggestionsError ? (
                  <div className="payment-suggestions-message payment-suggestions-error">
                    {policySuggestionsError}
                  </div>
                ) : filteredPolicySuggestions.length > 0 ? (
                  filteredPolicySuggestions.map((item) => (
                    <button
                      key={item.policyIdentifier}
                      type="button"
                      className="payment-policy-suggestion"
                      onMouseDown={(event) => event.preventDefault()}
                      onClick={() =>
                        handlePolicySuggestionSelect(item.policyIdentifier)
                      }
                    >
                      <span className="payment-suggestion-icon">
                        <FileText size={18} />
                      </span>

                      <span className="payment-suggestion-details">
                        <strong>{item.policyIdentifier}</strong>
                        <small>{item.policyName}</small>
                      </span>

                      <ArrowRight size={16} />
                    </button>
                  ))
                ) : (
                  <div className="payment-suggestions-message">
                    {myPolicies.length === 0
                      ? "You don't have any registered policies yet."
                      : "No matching policies found."}
                  </div>
                )}
              </div>
            )}
          </div>

          <button type="submit" disabled={loading || processingPayment}>
            {loading ? (
              <RefreshCw size={17} className="payments-spin" />
            ) : (
              <Search size={17} />
            )}
            {loading ? "Searching..." : "View Policy"}
          </button>
        </form>

        {error && (
          <div className="payment-error" role="alert">
            <AlertCircle size={17} />
            {error}
          </div>
        )}
      </section>

      {/* Empty state */}
      {!policy && !loading && (
        <div className="payment-empty-state">
          <div className="payment-empty-icon">
            <ShieldCheck size={32} />
          </div>

          <h3>Your policy workspace starts here</h3>

          <p>
            Select a policy above to view its information,
            premium installments and payment history.
          </p>
        </div>
      )}

      {loading && (
        <div className="payment-loading">
          <RefreshCw size={22} className="payments-spin" />
          <span>Retrieving your policy information...</span>
        </div>
      )}

      {policy && (
        <>
          {/* Selected policy overview */}
          <section className="policy-overview-card">
            <div className="policy-overview-top">
              <div className="policy-product-icon">
                <ShieldCheck size={25} />
              </div>

              <div className="policy-overview-title">
                <span className="payments-eyebrow">YOUR SELECTED POLICY</span>
                <h2>{policy.policyName}</h2>
                <span className="policy-overview-id">
                  {policy.policyIdentifier}
                </span>
              </div>

              <div className="policy-overview-customer">
                <UserRound size={17} />
                <span>{policy.customerName}</span>
              </div>
            </div>

            <div className="policy-overview-metrics">
              <div>
                <span>Total Premium Payable</span>
                <strong>{formatCurrency(policy.totalPremiumPayable)}</strong>
              </div>

              <div>
                <span>Total Premium Paid</span>
                <strong className="metric-paid">
                  {formatCurrency(policy.totalPremiumPaid)}
                </strong>
              </div>

              <div>
                <span>Remaining Premium</span>
                <strong>
                  {formatCurrency(policy.totalRemainingPremiumAmount)}
                </strong>
              </div>
            </div>
          </section>

          {/* Navigation tabs */}
          <nav className="payment-tabs" aria-label="Policy payment sections">
            <button
              type="button"
              className={activeTab === "policy" ? "active" : ""}
              onClick={() => setActiveTab("policy")}
            >
              <FileText size={17} />
              Policy Information
            </button>

            <button
              type="button"
              className={activeTab === "installments" ? "active" : ""}
              onClick={() => setActiveTab("installments")}
            >
              <CalendarDays size={17} />
              Installments
              <span className="tab-count">{installments.length}</span>
            </button>

            <button
              type="button"
              className={activeTab === "history" ? "active" : ""}
              onClick={() => setActiveTab("history")}
            >
              <History size={17} />
              Payment History
              <span className="tab-count">{paymentHistory.length}</span>
            </button>
          </nav>

          {/* Policy Information tab */}
          {activeTab === "policy" && (
            <section className="payment-tab-panel">
              <div className="panel-heading">
                <div>
                  <span className="payments-eyebrow">POLICY DETAILS</span>
                  <h2>Policy Information</h2>
                  <p>Review the important details of your selected policy.</p>
                </div>

                <span className="panel-icon">
                  <FileText size={20} />
                </span>
              </div>

              <div className="policy-details-grid">
                <div className="policy-detail-item">
                  <span>Policy Name</span>
                  <strong>{policy.policyName || "—"}</strong>
                </div>

                <div className="policy-detail-item">
                  <span>Policy Identifier</span>
                  <strong>{policy.policyIdentifier || "—"}</strong>
                </div>

                <div className="policy-detail-item">
                  <span>Customer Name</span>
                  <strong>{policy.customerName || "—"}</strong>
                </div>

                <div className="policy-detail-item">
                  <span>Policy Term</span>
                  <strong>{policy.policyTerm ?? "—"} Months</strong>
                </div>

                <div className="policy-detail-item">
                  <span>Policy Start Date</span>
                  <strong>{formatDate(policy.policyStartDate)}</strong>
                </div>

                <div className="policy-detail-item">
                  <span>Policy Maturity Date</span>
                  <strong>{formatDate(policy.policyMaturityDate)}</strong>
                </div>
              </div>

              <div className="policy-info-note">
                <ShieldCheck size={19} />
                <p>Your policy details are retrieved from your HealthDekho account.</p>
              </div>
            </section>
          )}

          {/* Installments tab */}
          {activeTab === "installments" && (
            <section className="payment-tab-panel">
              <div className="panel-heading panel-heading-wrap">
                <div>
                  <span className="payments-eyebrow">PREMIUM SCHEDULE</span>
                  <h2>Installments</h2>
                  <p>Select one eligible installment per transaction. Use a separate transaction reference for each installment.</p>
                </div>

                <span className="panel-count">
                  {installments.length} installments
                </span>
              </div>

              {installments.length === 0 ? (
                <div className="payment-no-installments">
                  No installment schedule is available for this policy.
                </div>
              ) : (
                <div className="installment-table-wrapper">
                  <table className="installment-table">
                    <thead>
                      <tr>
                        <th>Select</th>
                        <th>Installment</th>
                        <th>Premium Amount</th>
                        <th>Remaining Amount</th>
                        <th>Overdue Penalty</th>
                        <th>Total Payable</th>
                        <th>Due Date</th>
                        <th>Grace Period End</th>
                        <th>Payment Status</th>
                      </tr>
                    </thead>

                    <tbody>
                      {installments.map((item) => (
                        <tr key={item.installmentId}>
                          <td>
                            <input
                              type="radio"
                              name="selectedInstallment"
                              checked={selectedInstallmentIds.includes(
                                item.installmentId
                              )}
                              disabled={
                                !item.paymentEligible || processingPayment
                              }
                              onChange={(event) =>
                                handleInstallmentSelection(
                                  item.installmentId,
                                  event.target.checked
                                )
                              }
                              aria-label={`Select installment ${item.installmentNumber}`}
                            />
                          </td>

                          <td>
                            <strong>#{item.installmentNumber}</strong>
                          </td>

                          <td>{formatCurrency(item.premiumAmount)}</td>
                          <td>{formatCurrency(item.remainingAmount)}</td>
                          <td>{formatCurrency(item.overduePenalty)}</td>
                          <td>
                            <strong>{formatCurrency(item.totalPayable)}</strong>
                          </td>
                          <td>{formatDate(item.dueDate)}</td>
                          <td>{formatDate(item.gracePeriodEndDate)}</td>

                          <td>
                            <span
                              className={`installment-status ${getStatusClass(
                                item.paymentStatus
                              )}`}
                            >
                              {getStatusIcon(item.paymentStatus)}
                              {String(item.paymentStatus || "UNKNOWN").replaceAll("_", " ")}
                            </span>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

              {installments.length > 0 && (
                <div className="installment-action-bar">
                  <div>
                    <strong>{selectedInstallmentIds.length === 1 ? "1 installment selected" : "No installment selected"}</strong>
                    <span>
                      {selectedInstallmentIds.length
                        ? `Premium: ${formatCurrency(selectedOutstandingAmount)} | Penalty: ${formatCurrency(selectedOverduePenalty)} | Total: ${formatCurrency(selectedTotalPayable)}`
                        : "Choose one eligible installment to continue."}
                    </span>
                  </div>

                  <button
                    type="button"
                    className="primary-payment-button"
                    disabled={
                      selectedInstallmentIds.length === 0 ||
                      processingPayment
                    }
                    onClick={openPaymentModal}
                  >
                    <CreditCard size={17} />
                    Pay Installment
                  </button>
                </div>
              )}

              {paymentSuccess && (
                <div className="payment-success-message" role="status">
                  <CheckCircle2 size={21} />
                  <div>
                    <strong>Payment successful</strong>
                    <p>{paymentSuccess}</p>
                  </div>
                </div>
              )}
            </section>
          )}

          {/* Payment History tab */}
          {activeTab === "history" && (
            <section className="payment-tab-panel">
              <div className="panel-heading panel-heading-wrap">
                <div>
                  <span className="payments-eyebrow">TRANSACTION RECORDS</span>
                  <h2>Payment History</h2>
                  <p>Review previous premium payments and transaction details.</p>
                </div>

                <span className="panel-count">
                  {paymentHistory.length} transactions
                </span>
              </div>

              {paymentHistory.length === 0 ? (
                <div className="payment-no-installments">
                  <History size={25} />
                  <strong>No payment history yet</strong>
                  <span>Completed transactions will appear here.</span>
                </div>
              ) : (
                <div className="installment-table-wrapper">
                  <table className="installment-table history-table">
                    <thead>
                      <tr>
                        <th>Installment</th>
                        <th>Transaction Reference</th>
                        <th>Payment Date</th>
                        <th>Premium Paid</th>
                        <th>Penalty Amount</th>
                        <th>Payment Method</th>
                      </tr>
                    </thead>

                    <tbody>
                      {paymentHistory.map((payment) => (
                        <tr key={payment.paymentId}>
                          <td>
                            <strong>#{payment.installmentNumber}</strong>
                          </td>
                          <td>{payment.transactionReference}</td>
                          <td>{formatDate(payment.paymentDate)}</td>
                          <td>{formatCurrency(payment.amountPaid)}</td>
                          <td>{formatCurrency(payment.penaltyAmount)}</td>
                          <td>{payment.paymentMethod}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

              {paymentSuccess && (
                <div className="payment-success-message" role="status">
                  <CheckCircle2 size={21} />
                  <div>
                    <strong>Latest payment successful</strong>
                    <p>{paymentSuccess}</p>
                    {paymentResult.length > 0 && (
                      <span>
                        Premium paid: {formatCurrency(totalPremiumCollected)}
                        {" · "}
                        Penalty: {formatCurrency(totalPenaltyCollected)}
                      </span>
                    )}
                  </div>
                </div>
              )}
            </section>
          )}
        </>
      )}

      {/* Payment modal */}
      {showPaymentModal && policy && (
        <div
          className="payment-modal-backdrop"
          onMouseDown={(event) => {
            if (
              event.target === event.currentTarget &&
              !processingPayment
            ) {
              setShowPaymentModal(false);
            }
          }}
        >
          <section
            className="payment-modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="payment-modal-title"
          >
            <div className="payment-modal-header">
              <div>
                <span className="payments-eyebrow">SECURE PAYMENT</span>
                <h2 id="payment-modal-title">Make Premium Payment</h2>
                <p>{policy.policyName} · {policy.policyIdentifier}</p>
              </div>

              <button
                type="button"
                className="modal-close-button"
                aria-label="Close payment window"
                disabled={processingPayment}
                onClick={() => setShowPaymentModal(false)}
              >
                <X size={20} />
              </button>
            </div>

            <form onSubmit={handlePaymentSubmit}>
              <div className="modal-selected-installments">
                <div className="modal-summary-title">
                  <ReceiptText size={18} />
                  <strong>Selected installment</strong>
                </div>

                {selectedInstallments.map((item) => (
                  <div
                    className="modal-installment-row"
                    key={item.installmentId}
                  >
                    <span>Installment #{item.installmentNumber}</span>
                    <strong>{formatCurrency(item.remainingAmount)}</strong>
                  </div>
                ))}

                <div className="modal-total-row">
                  <span>Remaining Premium</span>
                  <strong>{formatCurrency(selectedOutstandingAmount)}</strong>
                </div>

                <div className="modal-total-row">
                  <span>Overdue Penalty</span>
                  <strong>{formatCurrency(selectedOverduePenalty)}</strong>
                </div>

                <div className="modal-total-row">
                  <span>Total Payable</span>
                  <strong>{formatCurrency(selectedTotalPayable)}</strong>
                </div>
              </div>

              <div className="payment-form-grid">
                <div className="payment-form-field">
                  <label htmlFor="paymentAmount">Premium Amount (₹)</label>
                  <input
                    id="paymentAmount"
                    type="number"
                    min="0.01"
                    max={selectedOutstandingAmount}
                    step="0.01"
                    value={paymentAmount}
                    onChange={(event) => setPaymentAmount(event.target.value)}
                    placeholder="Enter premium amount"
                    disabled={processingPayment}
                    required
                  />
                  <small>
                    Maximum: {formatCurrency(selectedOutstandingAmount)}
                  </small>
                </div>

                <div className="payment-form-field">
                  <label htmlFor="transactionReference">
                    Transaction Reference
                  </label>
                  <input
                    id="transactionReference"
                    type="text"
                    maxLength={100}
                    value={transactionReference}
                    onChange={(event) =>
                      setTransactionReference(event.target.value)
                    }
                    placeholder="Enter unique transaction reference"
                    disabled={processingPayment}
                    required
                  />
                </div>

                <div className="payment-form-field">
                  <label htmlFor="paymentMethod">Payment Method</label>
                  <select
                    id="paymentMethod"
                    value={paymentMethod}
                    onChange={(event) => setPaymentMethod(event.target.value)}
                    disabled={processingPayment}
                    required
                  >
                    <option value="">Select payment method</option>
                    <option value="UPI">UPI</option>
                    <option value="CARD">Debit / Credit Card</option>
                    <option value="NET_BANKING">Net Banking</option>
                    <option value="BANK_TRANSFER">Bank Transfer</option>
                  </select>
                </div>
              </div>

              <div className="payment-form-note">
                <AlertCircle size={17} />
                <p>
                  The entered amount represents the premium payment.
                  Any applicable late penalty will be calculated separately
                  by the backend.
                </p>
              </div>

              <div className="payment-modal-actions">
                <button
                  type="button"
                  className="secondary-payment-button"
                  disabled={processingPayment}
                  onClick={() => setShowPaymentModal(false)}
                >
                  Cancel
                </button>

                <button
                  type="submit"
                  className="primary-payment-button"
                  disabled={processingPayment}
                >
                  {processingPayment ? (
                    <>
                      <RefreshCw size={17} className="payments-spin" />
                      Processing...
                    </>
                  ) : (
                    <>
                      <Wallet size={17} />
                      Confirm Payment
                    </>
                  )}
                </button>
              </div>
            </form>
          </section>
        </div>
      )}
    </div>
  );
}

export default PaymentsPage;