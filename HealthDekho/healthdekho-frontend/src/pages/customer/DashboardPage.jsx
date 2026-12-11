import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import {
  ShieldCheck,
  Wallet,
  CalendarDays,
  ArrowUpRight,
  RefreshCw,
  FileText,
  Compass,
  Sparkles,
  CreditCard,
  ArrowRight,
  ArrowLeft,
} from "lucide-react";

import api from "../../services/api";
import "./DashboardPage.css";

function formatCurrency(amount) {
  return new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    maximumFractionDigits: 0,
  }).format(amount);
}

function formatTerm(months) {
  const years = Math.floor(months / 12);
  const remainingMonths = months % 12;

  if (years && remainingMonths) {
    return `${years} years ${remainingMonths} months`;
  }

  if (years) return `${years} years`;

  return `${months} months`;
}

function DashboardPage() {
  const navigate = useNavigate();

  const [policies, setPolicies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [showPolicies, setShowPolicies] = useState(false);

  // Used by the Refresh and Try Again buttons.
  const fetchPolicies = async () => {
    setLoading(true);
    setError("");

    try {
      const response = await api.get("/customer/dashboard/policies");
      setPolicies(response.data);
    } catch (err) {
      if (err.response?.status === 401) {
        sessionStorage.removeItem("accessToken");
        navigate("/login", { replace: true });
        return;
      }

      setError(
        err.response?.data?.message ||
          "Unable to load your policies. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  // Load policies when the dashboard first opens.
  useEffect(() => {
    let cancelled = false;

    const loadPolicies = async () => {
      try {
        const response = await api.get("/customer/dashboard/policies");

        if (cancelled) return;

        setPolicies(response.data);
      } catch (err) {
        if (cancelled) return;

        if (err.response?.status === 401) {
          sessionStorage.removeItem("accessToken");
          navigate("/login", { replace: true });
          return;
        }

        setError(
          err.response?.data?.message ||
            "Unable to load your policies. Please try again."
        );
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    };

    loadPolicies();

    return () => {
      cancelled = true;
    };
  }, [navigate]);

  const activePolicies = policies.filter(
    (policy) => policy.policyStatus === "ACTIVE"
  ).length;

  const totalCoverage = policies.reduce(
    (total, policy) => total + Number(policy.sumInsured),
    0
  );

  const quickActions = [
    {
      title: "My Insurance Policies",
      description:
        "Review your registered policies and insurance coverage details.",
      icon: ShieldCheck,
      className: "action-orange",
      buttonText: "View policies",
      onClick: () => setShowPolicies(true),
      disabled: false,
    },
    {
      title: "Explore Insurance Plans",
      description:
        "Discover available insurance products and find a plan that suits your needs.",
      icon: Compass,
      className: "action-blue",
      buttonText: "Explore plans",
      onClick: () => navigate("/products"),
      disabled: false,
    },
    {
      title: "AI Recommendations",
      description:
        "Get personalized insurance suggestions based on your goals and preferences.",
      icon: Sparkles,
      className: "action-purple",
      buttonText: "Check recommendations",
      onClick: () => navigate("/recommendations"),
      disabled: false,
    },
    {
      title: "Manage Payments",
      description:
        "View your premium payment information and payment history.",
      icon: CreditCard,
      className: "action-green",
      buttonText: "Manage payments",
      onClick: () => navigate("/payments"),
      disabled: false,
    },
  ];

  return (
    <div className="dashboard">
      {/* Dashboard Heading */}
      <div className="dashboard-heading">
        <div>
          <span className="dashboard-eyebrow">
            YOUR INSURANCE OVERVIEW
          </span>

          <h1>My Dashboard</h1>

          <p>
            Everything you need to manage your insurance, in one place.
          </p>
        </div>

        <button
          className="refresh-button"
          onClick={fetchPolicies}
          disabled={loading}
        >
          <RefreshCw
            size={17}
            className={loading ? "refresh-spin" : ""}
          />
          Refresh
        </button>
      </div>

      {/* Dashboard Home View */}
      {!showPolicies && (
        <>
          {/* 1. Dashboard Statistics - FIRST */}
          <section className="dashboard-stats">
            <div className="stat-card">
              <div className="stat-icon stat-blue">
                <ShieldCheck size={23} />
              </div>

              <div>
                <span>Total Policies</span>
                <strong>
                  {loading ? "—" : policies.length}
                </strong>
                <small>Your registered policies</small>
              </div>
            </div>

            <div className="stat-card">
              <div className="stat-icon stat-green">
                <FileText size={23} />
              </div>

              <div>
                <span>Active Policies</span>
                <strong>
                  {loading ? "—" : activePolicies}
                </strong>
                <small>Currently active coverage</small>
              </div>
            </div>

            <div className="stat-card">
              <div className="stat-icon stat-purple">
                <Wallet size={23} />
              </div>

              <div>
                <span>Total Coverage</span>
                <strong>
                  {loading ? "—" : formatCurrency(totalCoverage)}
                </strong>
                <small>Combined sum insured</small>
              </div>
            </div>
          </section>

          {/* 2. Quick Actions - SECOND */}
          <section className="quick-actions-section">
            <div className="quick-actions-heading">
              <div>
                <h2>What would you like to do?</h2>
                <p>
                  Access your important insurance services quickly.
                </p>
              </div>
            </div>

            <div className="quick-actions-grid">
              {quickActions.map((action) => {
                const Icon = action.icon;

                return (
                  <article
                    className="quick-action-card"
                    key={action.title}
                  >
                    <div
                      className={`quick-action-icon ${action.className}`}
                    >
                      <Icon size={24} />
                    </div>

                    <h3>{action.title}</h3>

                    <p>{action.description}</p>

                    <button
                      type="button"
                      className="quick-action-button"
                      onClick={action.onClick || undefined}
                      disabled={action.disabled}
                    >
                      {action.buttonText}

                      {!action.disabled && (
                        <ArrowRight size={16} />
                      )}
                    </button>
                  </article>
                );
              })}
            </div>
          </section>
        </>
      )}

      {/* Registered Policies - Only after clicking View Policies */}
      {showPolicies && (
        <section className="policies-section">
          <div className="policies-back-heading">
            <button
              type="button"
              className="back-dashboard-button"
              onClick={() => setShowPolicies(false)}
            >
              <ArrowLeft size={17} />
              Back to Dashboard
            </button>

            <div className="section-heading">
              <div>
                <span className="dashboard-eyebrow">
                  YOUR REGISTERED INSURANCE
                </span>

                <h2>Your Insurance Policies</h2>

                <p>
                  View the details of your registered insurance policies.
                </p>
              </div>

              <span className="policy-count">
                {policies.length}{" "}
                {policies.length === 1 ? "Policy" : "Policies"}
              </span>
            </div>
          </div>

          {loading && (
            <div className="dashboard-loading" role="status">
              <span className="dashboard-spinner" />
              <p>Loading your insurance policies...</p>
            </div>
          )}

          {!loading && error && (
            <div
              className="dashboard-message error-message"
              role="alert"
            >
              <p>{error}</p>

              <button onClick={fetchPolicies}>
                Try again
              </button>
            </div>
          )}

          {!loading && !error && policies.length === 0 && (
            <div className="dashboard-empty">
              <div className="empty-icon">
                <ShieldCheck size={35} />
              </div>

              <h3>Your insurance journey starts here!</h3>

              <p>
                You haven't registered any policies yet.
                Explore available insurance products to get started.
              </p>

              <button
                className="empty-explore-button"
                onClick={() => navigate("/products")}
              >
                Explore available plans
                <ArrowRight size={17} />
              </button>
            </div>
          )}

          {!loading && !error && policies.length > 0 && (
            <div className="policy-grid">
              {policies.map((policy) => (
                <article
                  className="policy-card"
                  key={policy.policyNumber}
                >
                  <div className="policy-card-top">
                    <div className="policy-type-icon">
                      <ShieldCheck size={22} />
                    </div>

                    <span
                      className={`policy-status ${
                        policy.policyStatus === "ACTIVE"
                          ? "status-active"
                          : "status-other"
                      }`}
                    >
                      {policy.policyStatus.replaceAll("_", " ")}
                    </span>
                  </div>

                  <span className="policy-type-label">
                    {policy.policyType} INSURANCE
                  </span>

                  <h3>{policy.policyName}</h3>

                  <p className="policy-number">
                    Policy ID: {policy.policyNumber}
                  </p>

                  <div className="policy-coverage">
                    <span>Sum Insured</span>
                    <strong>
                      {formatCurrency(policy.sumInsured)}
                    </strong>
                  </div>

                  <div className="policy-details">
                    <div>
                      <span>Premium Amount</span>
                      <strong>
                        {formatCurrency(policy.premiumAmount)}
                      </strong>
                      <small>
                        {policy.premiumFrequency.toLowerCase()}
                      </small>
                    </div>

                    <div>
                      <span>Policy Term</span>
                      <strong>
                        {formatTerm(policy.policyTermMonths)}
                      </strong>
                    </div>
                  </div>

                  <div className="policy-dates">
                    <div>
                      <CalendarDays size={16} />
                      <span>Start: {policy.startDate}</span>
                    </div>

                    <div>
                      <CalendarDays size={16} />
                      <span>Maturity: {policy.maturityDate}</span>
                    </div>
                  </div>

                  <div className="policy-card-footer">
                    <span>Policy overview</span>
                    <ArrowUpRight size={18} />
                  </div>
                </article>
              ))}
            </div>
          )}
        </section>
      )}
    </div>
  );
}

export default DashboardPage;