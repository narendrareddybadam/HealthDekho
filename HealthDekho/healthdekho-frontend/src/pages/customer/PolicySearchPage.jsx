
import { useEffect, useMemo, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import {
  Search,
  ShieldCheck,
  FileText,
  Wallet,
  ChevronRight,
  ChevronLeft,
  RefreshCw,
  AlertCircle,
  X,
  ArrowLeft,
} from "lucide-react";
import api from "../../services/api";
import "./PolicySearchPage.css";

const PAGE_SIZE = 10;

function PolicySearchPage() {
  const location = useLocation();
  const navigate = useNavigate();

  const searchParams = new URLSearchParams(location.search);
  const globalSearch = searchParams.get("search") || "";

  const [profile, setProfile] = useState(null);
  const [myPolicies, setMyPolicies] = useState([]);
  const [results, setResults] = useState([]);
  const [selectedPolicy, setSelectedPolicy] = useState(null);

  const [loading, setLoading] = useState(true);
  const [searching, setSearching] = useState(false);
  const [error, setError] = useState("");

  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  // Load the logged-in customer's profile and registered policies.
  useEffect(() => {
    let cancelled = false;

    const loadCustomerData = async () => {
      setLoading(true);
      setError("");

      try {
        const [profileResponse, policiesResponse] = await Promise.all([
          api.get("/customer/profile"),
          api.get("/customer/policies/my-policies"),
        ]);

        if (cancelled) return;

        setProfile(profileResponse.data);
        setMyPolicies(
          Array.isArray(policiesResponse.data)
            ? policiesResponse.data
            : []
        );
      } catch (err) {
        if (cancelled) return;

        if (err.response?.status === 401) {
          sessionStorage.removeItem("accessToken");
          navigate("/login", { replace: true });
          return;
        }

        setError(
          err.response?.data?.message ||
            "Unable to load your registered policies."
        );
      } finally {
        if (!cancelled) setLoading(false);
      }
    };

    loadCustomerData();

    return () => {
      cancelled = true;
    };
  }, [navigate]);

  // Show only the authenticated customer's registered policies.
  const filteredPolicies = useMemo(() => {
    const query = globalSearch.trim().toLowerCase();

    if (!query) return myPolicies;

    const customerName = profile?.fullName?.trim().toLowerCase() || "";

    // If the search matches the logged-in customer's name,
    // show all of their registered policies.
    if (customerName && customerName.includes(query)) {
      return myPolicies;
    }

    return myPolicies.filter((policy) =>
      [
        policy.policyIdentifier,
        policy.policyName,
        policy.policyType,
      ].some((value) => value?.toLowerCase().includes(query))
    );
  }, [myPolicies, profile, globalSearch]);

  const formatCurrency = (amount) =>
    new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 2,
    }).format(Number(amount ?? 0));

  const formatDate = (value) => {
    if (!value) return "—";

    const date = new Date(`${value}T00:00:00`);

    if (Number.isNaN(date.getTime())) return value;

    return date.toLocaleDateString("en-IN", {
      day: "2-digit",
      month: "short",
      year: "numeric",
    });
  };

  const getStatusClass = (status) =>
    `status-badge status-${(status || "PENDING").toLowerCase()}`;

  // Search a selected registered policy using the existing FR-5 API.
  const searchPolicy = async (policyIdentifier, requestedPage = 0) => {
    setSearching(true);
    setError("");
    setSelectedPolicy(null);

    try {
      const response = await api.get("/customer/policies/search", {
        params: {
          policyIdentifier,
          page: requestedPage,
          size: PAGE_SIZE,
        },
      });

      const data = response.data;

      setResults(data.content || []);
      setPage(data.page ?? requestedPage);
      setTotalPages(data.totalPages ?? 0);
      setTotalElements(data.totalElements ?? 0);
    } catch (err) {
      if (err.response?.status === 401) {
        sessionStorage.removeItem("accessToken");
        navigate("/login", { replace: true });
        return;
      }

      setResults([]);
      setTotalPages(0);
      setTotalElements(0);

      setError(
        err.response?.data?.message ||
          "Unable to retrieve policy information."
      );
    } finally {
      setSearching(false);
    }
  };

  // A selected policy must first be found in the logged-in customer's list.
  const handleSelectPolicy = (policy) => {
    const belongsToCustomer = myPolicies.some(
      (item) =>
        item.policyIdentifier?.toLowerCase() ===
        policy.policyIdentifier?.toLowerCase()
    );

    if (!belongsToCustomer) {
      setError("This policy is not registered under your account.");
      return;
    }

    setSelectedPolicy(policy);
    searchPolicy(policy.policyIdentifier);
  };

  // When the global search contains a registered policy identifier,
  // load the complete FR-5 result after the customer policy list is ready.
  useEffect(() => {
    if (loading || !globalSearch.trim() || myPolicies.length === 0) return;

    const query = globalSearch.trim().toLowerCase();
    const matchingPolicy = myPolicies.find(
      (policy) => policy.policyIdentifier?.toLowerCase() === query
    );

    if (!matchingPolicy) return;

    let cancelled = false;

    const loadMatchingPolicy = async () => {
      setSearching(true);
      setError("");

      try {
        const response = await api.get("/customer/policies/search", {
          params: {
            policyIdentifier: matchingPolicy.policyIdentifier,
            page: 0,
            size: PAGE_SIZE,
          },
        });

        if (cancelled) return;

        setSelectedPolicy(matchingPolicy);
        setResults(response.data.content || []);
        setPage(response.data.page ?? 0);
        setTotalPages(response.data.totalPages ?? 0);
        setTotalElements(response.data.totalElements ?? 0);
      } catch (err) {
        if (cancelled) return;

        if (err.response?.status === 401) {
          sessionStorage.removeItem("accessToken");
          navigate("/login", { replace: true });
          return;
        }

        setError(
          err.response?.data?.message ||
            "Unable to retrieve policy information."
        );
      } finally {
        if (!cancelled) setSearching(false);
      }
    };

    loadMatchingPolicy();

    return () => {
      cancelled = true;
    };
  }, [loading, globalSearch, myPolicies, navigate]);

  const handleClearSearch = () => {
    navigate("/policy-search", { replace: true });
    setResults([]);
    setSelectedPolicy(null);
    setError("");
    setPage(0);
    setTotalPages(0);
    setTotalElements(0);
  };

  const handleBack = () => {
    setSelectedPolicy(null);
    setResults([]);
    setError("");
  };

  const handlePagination = (nextPage) => {
    if (!selectedPolicy) return;

    searchPolicy(selectedPolicy.policyIdentifier, nextPage);
  };

  const matchingPolicyCount = filteredPolicies.length;

  return (
    <div className="policy-search-page">
      <div className="policy-search-header">
        <div>
          <span className="policy-search-eyebrow">
            <ShieldCheck size={14} />
            POLICY MANAGEMENT
          </span>

          <h1>
            {selectedPolicy ? "Policy Details" : "My Registered Policies"}
          </h1>

          <p>
            {selectedPolicy
              ? "View your insurance policy and premium payment information."
              : "Find and view the policies registered under your account."}
          </p>
        </div>

        <div className="policy-search-header-icon">
          {selectedPolicy ? <FileText size={30} /> : <Search size={30} />}
        </div>
      </div>

      {error && (
        <div className="policy-search-error" role="alert">
          <AlertCircle size={18} />
          <span>{error}</span>
          <button
            type="button"
            onClick={() => setError("")}
            aria-label="Dismiss error"
          >
            <X size={16} />
          </button>
        </div>
      )}

      {loading ? (
        <div className="policy-search-loading">
          <RefreshCw size={25} className="policy-spin" />
          <p>Loading your registered policies...</p>
        </div>
      ) : selectedPolicy ? (
        <>
          <div className="policy-detail-navigation">
            <button
              type="button"
              className="policy-back-button"
              onClick={handleBack}
            >
              <ArrowLeft size={16} />
              Back to My Policies
            </button>
          </div>

          {searching ? (
            <div className="policy-search-loading">
              <RefreshCw size={25} className="policy-spin" />
              <p>Loading complete policy information...</p>
            </div>
          ) : results.length > 0 ? (
            <>
              {results.map((policy) => (
                <section
                  className="policy-detail-card"
                  key={policy.policyIdentifier}
                >
                  <div className="policy-detail-top">
                    <div>
                      <span className="policy-detail-label">
                        POLICY IDENTIFIER
                      </span>
                      <h2>{policy.policyIdentifier}</h2>
                    </div>

                    <span className={getStatusClass(policy.premiumPaymentStatus)}>
                      {policy.premiumPaymentStatus?.replaceAll("_", " ") ||
                        "PENDING"}
                    </span>
                  </div>

                  <h3 className="policy-detail-name">
                    {policy.policyName}
                  </h3>

                  <div className="policy-detail-grid">
                    <div className="policy-detail-item">
                      <span>Customer Name</span>
                      <strong>{policy.customerName}</strong>
                    </div>

                    <div className="policy-detail-item">
                      <span>Date of Birth</span>
                      <strong>{formatDate(policy.dateOfBirth)}</strong>
                    </div>

                    <div className="policy-detail-item">
                      <span>Policy Type</span>
                      <strong>{policy.policyType}</strong>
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

                  <div className="policy-premium-heading">
                    <Wallet size={19} />
                    Premium Overview
                  </div>

                  <div className="policy-premium-grid">
                    <div className="policy-premium-item">
                      <span>Total Premium Payable</span>
                      <strong>
                        {formatCurrency(policy.totalPremiumPayable)}
                      </strong>
                    </div>

                    <div className="policy-premium-item paid">
                      <span>Total Premium Paid</span>
                      <strong>
                        {formatCurrency(policy.totalPremiumPaid)}
                      </strong>
                    </div>

                    <div className="policy-premium-item remaining">
                      <span>Remaining Premium</span>
                      <strong>
                        {formatCurrency(policy.remainingPremium)}
                      </strong>
                    </div>
                  </div>
                </section>
              ))}

              {totalPages > 1 && (
                <div className="policy-pagination">
                  <span>
                    Page {page + 1} of {totalPages} · {totalElements} records
                  </span>

                  <div>
                    <button
                      type="button"
                      disabled={page === 0 || searching}
                      onClick={() => handlePagination(page - 1)}
                    >
                      <ChevronLeft size={16} />
                      Previous
                    </button>

                    <button
                      type="button"
                      disabled={page + 1 >= totalPages || searching}
                      onClick={() => handlePagination(page + 1)}
                    >
                      Next
                      <ChevronRight size={16} />
                    </button>
                  </div>
                </div>
              )}
            </>
          ) : !searching ? (
            <div className="policy-empty-state">
              <h3>Policy details unavailable</h3>
              <p>We couldn't find details for this registered policy.</p>
            </div>
          ) : null}
        </>
      ) : (
        <>
          <section className="my-policies-summary">
            <div className="my-policies-summary-icon">
              <FileText size={23} />
            </div>

            <div>
              <h2>Hello, {profile?.fullName || "Customer"}!</h2>
              <p>
                {globalSearch
                  ? `Your registered policies matching "${globalSearch}".`
                  : "Here are all the insurance policies registered under your account."}
              </p>
            </div>

            {globalSearch && (
              <button
                type="button"
                className="clear-global-search"
                onClick={handleClearSearch}
              >
                <X size={15} />
                Clear search
              </button>
            )}
          </section>

          <section className="my-policies-section">
            <div className="my-policies-heading">
              <div>
                <h2>
                  {globalSearch ? "Matching Policies" : "Your Policies"}
                </h2>
                <p>{matchingPolicyCount} registered policies found</p>
              </div>

              <span className="my-policies-count">
                {myPolicies.length} Total
              </span>
            </div>

            {filteredPolicies.length > 0 ? (
              <div className="my-policies-list">
                {filteredPolicies.map((policy) => (
                  <button
                    type="button"
                    key={policy.policyIdentifier}
                    className="my-policy-card"
                    onClick={() => handleSelectPolicy(policy)}
                  >
                    <div className="my-policy-card-icon">
                      <ShieldCheck size={22} />
                    </div>

                    <div className="my-policy-card-content">
                      <span>{policy.policyType}</span>
                      <h3>{policy.policyName}</h3>
                      <strong>{policy.policyIdentifier}</strong>
                    </div>

                    <div className="my-policy-card-action">
                      View details
                      <ChevronRight size={18} />
                    </div>
                  </button>
                ))}
              </div>
            ) : (
              <div className="policy-empty-state">
                <div className="empty-state-icon">
                  <Search size={27} />
                </div>

                <h3>
                  {myPolicies.length === 0
                    ? "No Registered Policies Yet"
                    : "No Matching Policies Found"}
                </h3>

                <p>
                  {myPolicies.length === 0
                    ? "Your registered policies will appear here once you have registered for an insurance plan."
                    : "Try searching with a different policy identifier or your registered customer name."}
                </p>

                {globalSearch && (
                  <button
                    type="button"
                    className="policy-back-button"
                    onClick={handleClearSearch}
                  >
                    View all policies
                  </button>
                )}
              </div>
            )}
          </section>
        </>
      )}
    </div>
  );
}

export default PolicySearchPage;
