
import { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import {
  ShieldCheck,
  UserRound,
  CalendarDays,
  Phone,
  Mail,
  Wallet,
  Clock,
  FileText,
  CheckCircle2,
  AlertCircle,
  LoaderCircle,
  ArrowLeft,
  Sparkles,
  X,
  ClipboardList,
} from "lucide-react";
import api from "../../services/api";
import "./PolicyRegistrationPage.css";

function PolicyRegistrationPage({ productCode: productCodeProp, onClose }) {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  const productCode =
    productCodeProp || searchParams.get("productCode");

  const isModal = typeof onClose === "function";

  const [preview, setPreview] = useState(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [registration, setRegistration] = useState(null);
  const [confirmed, setConfirmed] = useState(false);

  // Controls installment schedule expansion.
  const [showAllInstallments, setShowAllInstallments] = useState(false);

  const closeRegistration = () => {
    if (isModal) {
      onClose();
    } else {
      navigate("/products");
    }
  };

  // Load the complete registration preview from the backend.
  useEffect(() => {
    let cancelled = false;

    const loadPreview = async () => {
      if (!productCode) {
        setError("No insurance product was selected.");
        setLoading(false);
        return;
      }

      try {
        setLoading(true);
        setError("");
        setPreview(null);

        const response = await api.get(
          `/customer/policies/register/preview/${encodeURIComponent(
            productCode
          )}`
        );

        if (cancelled) return;

        setPreview(response.data);
        setShowAllInstallments(false);
      } catch (err) {
        if (err.response?.status === 401) {
          sessionStorage.removeItem("accessToken");
          navigate("/login", { replace: true });
          return;
        }

        if (!cancelled) {
          setError(
            err.response?.data?.message ||
              "Unable to prepare your policy preview. Please try again."
          );
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    };

    loadPreview();

    return () => {
      cancelled = true;
    };
  }, [productCode, navigate]);

  const formatCurrency = (amount) =>
    new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 2,
    }).format(Number(amount || 0));

  const formatDate = (date) => {
    if (!date) return "Not available";

    return new Date(`${date}T00:00:00`).toLocaleDateString("en-IN", {
      day: "2-digit",
      month: "long",
      year: "numeric",
    });
  };

  const formatTerm = (months) => {
    if (!months) return "Not available";

    const years = Math.floor(months / 12);
    const remainingMonths = months % 12;

    if (years && remainingMonths) {
      return `${years} years ${remainingMonths} months`;
    }

    if (years) return `${years} years`;

    return `${remainingMonths} months`;
  };

  // Register only after the customer confirms the preview.
  const handleRegistration = async () => {
    if (!confirmed) {
      setError("Please confirm that you have reviewed the policy details.");
      return;
    }

    setError("");
    setSubmitting(true);

    try {
      const response = await api.post(
        `/customer/policies/register/${encodeURIComponent(productCode)}`
      );

      setRegistration(response.data);
    } catch (err) {
      if (err.response?.status === 401) {
        sessionStorage.removeItem("accessToken");
        navigate("/login", { replace: true });
        return;
      }

      setError(
        err.response?.data?.message ||
          "Policy registration failed. Please review the details and try again."
      );
    } finally {
      setSubmitting(false);
    }
  };

  // Loading state
  if (loading) {
    return (
      <div className="registration-loading">
        <LoaderCircle className="registration-spinner" size={34} />
        <p>Preparing your registration details...</p>
      </div>
    );
  }

  // Successful registration
  if (registration) {
    return (
      <div className="registration-page">
        <section className="registration-success">
          <div className="registration-success-icon">
            <CheckCircle2 size={42} />
          </div>

          <span className="registration-success-label">
            REGISTRATION SUCCESSFUL
          </span>

          <h1>Your insurance policy is registered!</h1>

          <p>
            Congratulations! Your policy registration has been
            successfully completed.
          </p>

          <div className="registered-policy-number">
            <span>Policy Number</span>
            <strong>{registration.policyNumber}</strong>
          </div>

          <div className="registered-details">
            <div>
              <span>Policy Name</span>
              <strong>{registration.policyName}</strong>
            </div>

            <div>
              <span>Policy Type</span>
              <strong>{registration.policyType}</strong>
            </div>

            <div>
              <span>Policy Status</span>
              <strong>{registration.policyStatus}</strong>
            </div>

            <div>
              <span>Policy Term</span>
              <strong>
                {formatTerm(registration.policyTermMonths)}
              </strong>
            </div>

            <div>
              <span>Start Date</span>
              <strong>{formatDate(registration.startDate)}</strong>
            </div>

            <div>
              <span>Maturity Date</span>
              <strong>{formatDate(registration.maturityDate)}</strong>
            </div>

            <div>
              <span>Premium Frequency</span>
              <strong>{registration.premiumFrequency}</strong>
            </div>

            <div>
              <span>Premium Amount</span>
              <strong>
                {formatCurrency(registration.premiumAmount)}
              </strong>
            </div>

            <div>
              <span>Sum Insured</span>
              <strong>{formatCurrency(registration.sumInsured)}</strong>
            </div>

            <div>
              <span>Total Premium Payable</span>
              <strong>
                {formatCurrency(registration.totalPremiumPayable)}
              </strong>
            </div>

            <div>
              <span>Installment Count</span>
              <strong>{registration.installmentCount}</strong>
            </div>
          </div>

          <button
            className="registration-primary-button"
            onClick={() => {
              if (isModal) {
                onClose();
              }

              navigate("/dashboard");
            }}
          >
            Go to Dashboard
          </button>
        </section>
      </div>
    );
  }

  // Preview loading or validation error
  if (error && !preview) {
    return (
      <div className="registration-page">
        <div className="registration-error-card">
          <AlertCircle size={35} />
          <h2>Unable to prepare registration</h2>
          <p>{error}</p>

          <button
            className="registration-primary-button"
            onClick={closeRegistration}
          >
            Back to Explore Plans
          </button>
        </div>
      </div>
    );
  }

  if (!preview) return null;

  const installmentSchedule = preview.installmentSchedule || [];

  // Display five installments initially.
  const visibleInstallments = showAllInstallments
    ? installmentSchedule
    : installmentSchedule.slice(0, 5);

  return (
    <div
      className={`registration-page ${
        isModal ? "registration-modal-form" : ""
      }`}
    >
      {!isModal && (
        <button
          className="registration-back-button"
          onClick={() => navigate(-1)}
        >
          <ArrowLeft size={17} />
          Back
        </button>
      )}

      {isModal ? (
        <div className="registration-inline-heading">
          <p>
            Review your customer information and selected insurance plan
            before confirming.
          </p>
        </div>
      ) : (
        <div className="registration-heading">
          <span className="registration-eyebrow">
            <ShieldCheck size={15} />
            POLICY REGISTRATION
          </span>

          <h1>Review Your Insurance Details</h1>

          <p>
            Review your information and selected insurance plan before
            confirming registration.
          </p>
        </div>
      )}

      <div className="registration-banner">
        <div>
          <Sparkles size={23} />
        </div>

        <p>
          You're one step closer to securing your future.
          Please verify the details below.
        </p>
      </div>

      {/* Customer Information */}
      <section className="registration-card">
        <div className="registration-section-heading">
          <UserRound size={20} />

          <div>
            <h2>Customer Information</h2>
            <p>Your registered customer details</p>
          </div>
        </div>

        <div className="registration-details-grid">
          <div className="registration-detail">
            <span>Customer Name</span>
            <strong>{preview.customerName}</strong>
          </div>

          <div className="registration-detail">
            <span>Date of Birth</span>
            <strong>{formatDate(preview.dateOfBirth)}</strong>
          </div>

          <div className="registration-detail">
            <span>
              <Mail size={14} />
              Email Address
            </span>
            <strong>{preview.emailAddress}</strong>
          </div>

          <div className="registration-detail">
            <span>
              <Phone size={14} />
              Contact Information
            </span>
            <strong>{preview.contactNumber || "Not provided"}</strong>
          </div>
        </div>
      </section>

      {/* Selected Insurance Plan */}
      <section className="registration-card">
        <div className="registration-section-heading">
          <ShieldCheck size={20} />

          <div>
            <h2>Selected Insurance Plan</h2>
            <p>Product information retrieved from HealthDekho</p>
          </div>
        </div>

        <div className="selected-product-heading">
          <div>
            <span className="selected-product-code">
              {preview.productCode}
            </span>

            <h3>{preview.policyName}</h3>
          </div>

          <span className="selected-product-type">
            {preview.policyType}
          </span>
        </div>

        <div className="registration-details-grid">
          <div className="registration-detail">
            <span>Policy Term</span>
            <strong>
              {formatTerm(preview.policyTermMonths)}
            </strong>
          </div>

          <div className="registration-detail">
            <span>Sum Insured</span>
            <strong>{formatCurrency(preview.sumInsured)}</strong>
          </div>

          <div className="registration-detail">
            <span>Premium Frequency</span>
            <strong>{preview.premiumFrequency}</strong>
          </div>

          <div className="registration-detail">
            <span>Premium Amount</span>
            <strong>{formatCurrency(preview.premiumAmount)}</strong>
          </div>
        </div>
      </section>

      {/* Registration Information */}
      <section className="registration-card">
        <div className="registration-section-heading">
          <CalendarDays size={20} />

          <div>
            <h2>Registration Information</h2>
            <p>Calculated policy dates and financial details</p>
          </div>
        </div>

        <div className="registration-details-grid">
          <div className="registration-detail">
            <span>Policy Start Date</span>
            <strong>{formatDate(preview.startDate)}</strong>
          </div>

          <div className="registration-detail">
            <span>Policy Maturity Date</span>
            <strong>{formatDate(preview.maturityDate)}</strong>
          </div>

          <div className="registration-detail">
            <span>Total Premium Payable</span>
            <strong>
              {formatCurrency(preview.totalPremiumPayable)}
            </strong>
          </div>

          <div className="registration-detail">
            <span>
              <Wallet size={14} />
              Number of Installments
            </span>
            <strong>{preview.installmentCount}</strong>
          </div>
        </div>
      </section>

      {/* Installment Schedule */}
      <section className="registration-card">
        <div className="registration-section-heading">
          <ClipboardList size={20} />

          <div>
            <h2>Premium Installment Schedule</h2>
            <p>
              Review your installment amounts and payment deadlines
            </p>
          </div>
        </div>

        <div className="installment-summary">
          <div>
            <span>Total Installments</span>
            <strong>{preview.installmentCount}</strong>
          </div>

          <div>
            <span>Amount Per Installment</span>
            <strong>{formatCurrency(preview.premiumAmount)}</strong>
          </div>

          <div>
            <span>Total Payable</span>
            <strong>
              {formatCurrency(preview.totalPremiumPayable)}
            </strong>
          </div>
        </div>

        {installmentSchedule.length > 0 ? (
          <>
            <div className="installment-table-wrapper">
              <table className="installment-table">
                <thead>
                  <tr>
                    <th>Installment</th>
                    <th>Due Date</th>
                    <th>Grace Period Ends</th>
                    <th>Amount</th>
                  </tr>
                </thead>

                <tbody>
                  {visibleInstallments.map((installment) => (
                    <tr key={installment.installmentNumber}>
                      <td>
                        <span className="installment-number">
                          #{installment.installmentNumber}
                        </span>
                      </td>

                      <td>{formatDate(installment.dueDate)}</td>

                      <td>
                        {formatDate(installment.gracePeriodEndDate)}
                      </td>

                      <td className="installment-amount">
                        {formatCurrency(installment.scheduledAmount)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {installmentSchedule.length > 5 && (
              <button
                type="button"
                className="installment-view-more"
                onClick={() =>
                  setShowAllInstallments((previous) => !previous)
                }
                aria-expanded={showAllInstallments}
              >
                {showAllInstallments
                  ? "Show less"
                  : `View all ${installmentSchedule.length} installments`}
              </button>
            )}
          </>
        ) : (
          <p className="installment-empty">
            No installment schedule is available in the preview.
          </p>
        )}
      </section>

      {/* Customer Confirmation */}
      <div className="registration-confirmation">
        <label className="registration-checkbox">
          <input
            type="checkbox"
            checked={confirmed}
            onChange={(event) => {
              setConfirmed(event.target.checked);
              if (error) setError("");
            }}
          />

          <span>
            I have reviewed and understood my customer information,
            selected insurance plan, policy dates, premium details,
            and complete installment schedule. I confirm that I want
            to proceed with this registration.
          </span>
        </label>
      </div>

      {error && (
        <div className="registration-error-message" role="alert">
          <AlertCircle size={17} />
          {error}
        </div>
      )}

      {/* Action Buttons */}
      <div className="registration-submit-row">
        <button
          className="registration-secondary-button"
          onClick={closeRegistration}
          disabled={submitting}
        >
          {isModal ? (
            <>
              <X size={16} />
              Close
            </>
          ) : (
            <>
              <ArrowLeft size={16} />
              Cancel
            </>
          )}
        </button>

        <button
          className="registration-primary-button"
          onClick={handleRegistration}
          disabled={submitting || !confirmed}
        >
          {submitting ? (
            <>
              <LoaderCircle
                className="registration-spinner"
                size={18}
              />
              Registering...
            </>
          ) : (
            <>
              <FileText size={18} />
              Confirm Registration
            </>
          )}
        </button>
      </div>

      <p className="registration-security-note">
        <Clock size={14} />
        Your registration will be processed securely by HealthDekho.
      </p>
    </div>
  );
}

export default PolicyRegistrationPage;
