import { useEffect, useMemo, useRef, useState } from "react";
import {
  Search,
  ShieldCheck,
  HeartPulse,
  PiggyBank,
  CalendarDays,
  Wallet,
  RefreshCw,
  X,
  ArrowRight,
  Sparkles,
  ChevronDown,
} from "lucide-react";
import api from "../../services/api";
import PolicyRegistrationPage from "./PolicyRegistrationPage";
import "./AvailableProductsPage.css";

const formatCurrency = (amount) =>
  new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    maximumFractionDigits: 0,
  }).format(Number(amount || 0));

const formatTerm = (months = 0) => {
  const years = Math.floor(months / 12);
  const remainingMonths = months % 12;

  if (years && remainingMonths) {
    return `${years} years ${remainingMonths} months`;
  }
  if (years) return `${years} years`;
  return `${remainingMonths} months`;
};

const getProductIcon = (type) => {
  switch (type?.toUpperCase()) {
    case "HEALTH":
      return HeartPulse;
    case "SAVINGS":
      return PiggyBank;
    default:
      return ShieldCheck;
  }
};

function AvailableProductsPage() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");
  const [selectedType, setSelectedType] = useState("ALL");
  const [showSuggestions, setShowSuggestions] = useState(false);
  const [registrationProduct, setRegistrationProduct] = useState(null);

  const searchRef = useRef(null);
  const suggestionsRef = useRef(null);

  // Used by the Retry button.
  const fetchProducts = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get("/customer/products/available");

      setProducts(Array.isArray(response.data) ? response.data : []);
    } catch (err) {
      if (err.response?.status === 401) {
        sessionStorage.removeItem("accessToken");
        window.location.href = "/login";
        return;
      }

      setError(
        err.response?.data?.message ||
          "Unable to load available insurance plans. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  // Load products when the page first opens.
  useEffect(() => {
    let cancelled = false;

    const loadProducts = async () => {
      try {
        const response = await api.get("/customer/products/available");

        if (cancelled) return;

        setProducts(Array.isArray(response.data) ? response.data : []);
      } catch (err) {
        if (cancelled) return;

        if (err.response?.status === 401) {
          sessionStorage.removeItem("accessToken");
          window.location.href = "/login";
          return;
        }

        setError(
          err.response?.data?.message ||
            "Unable to load available insurance plans. Please try again."
        );
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    };

    loadProducts();

    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(() => {
    if (!registrationProduct) return;

    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = "hidden";

    const handleEscape = (event) => {
      if (event.key === "Escape") {
        setRegistrationProduct(null);
      }
    };

    document.addEventListener("keydown", handleEscape);

    return () => {
      document.body.style.overflow = previousOverflow;
      document.removeEventListener("keydown", handleEscape);
    };
  }, [registrationProduct]);

  useEffect(() => {
    const handleOutsideClick = (event) => {
      if (
        suggestionsRef.current &&
        !suggestionsRef.current.contains(event.target)
      ) {
        setShowSuggestions(false);
      }
    };

    document.addEventListener("mousedown", handleOutsideClick);

    return () => {
      document.removeEventListener("mousedown", handleOutsideClick);
    };
  }, []);

  const productTypes = useMemo(
    () => [
      "ALL",
      ...new Set(
        products.map((product) => product.policyType).filter(Boolean)
      ),
    ],
    [products]
  );

  const searchMatches = useMemo(() => {
    const term = search.trim().toLowerCase();

    if (!term) return [];

    return products.filter((product) => {
      return (
        product.policyName?.toLowerCase().includes(term) ||
        product.productCode?.toLowerCase().includes(term) ||
        product.policyType?.toLowerCase().includes(term)
      );
    });
  }, [products, search]);

  const suggestions = searchMatches.slice(0, 3);

  const filteredProducts = useMemo(() => {
    return products.filter((product) => {
      const term = search.trim().toLowerCase();

      const matchesSearch =
        !term ||
        product.policyName?.toLowerCase().includes(term) ||
        product.productCode?.toLowerCase().includes(term) ||
        product.policyType?.toLowerCase().includes(term);

      const matchesType =
        selectedType === "ALL" || product.policyType === selectedType;

      return matchesSearch && matchesType;
    });
  }, [products, search, selectedType]);

  const selectSuggestion = (product) => {
    setSearch(product.policyName);
    setSelectedType("ALL");
    setShowSuggestions(false);
    searchRef.current?.blur();
  };

  const clearSearch = () => {
    setSearch("");
    setShowSuggestions(false);
    searchRef.current?.focus();
  };

  const openRegistration = (product) => {
    setShowSuggestions(false);
    setRegistrationProduct(product);
  };

  const closeRegistration = () => {
    setRegistrationProduct(null);
  };

  return (
    <div className="products-page">
      <section className="products-heading">
        <div className="products-heading-content">
          <span className="eyebrow">
            <ShieldCheck size={14} />
            HEALTHDEKHO INSURANCE MARKETPLACE
          </span>

          <h1>Explore Insurance Plans</h1>

          <p>
            Discover protection that fits your needs. Compare plans and
            choose the right coverage for your future.
          </p>
        </div>

        <div className="products-count">
          <div className="products-count-icon">
            <ShieldCheck size={21} />
          </div>
          <div>
            <strong>{products.length}</strong>
            <span>Available plans</span>
          </div>
        </div>
      </section>

      <section className="products-discovery">
        <div className="products-discovery-heading">
          <div>
            <h2>Find your insurance plan</h2>
            <p>Search by plan name, product code or insurance category.</p>
          </div>
          <Sparkles size={22} />
        </div>

        <div className="products-toolbar">
          <div className="product-search-wrapper" ref={suggestionsRef}>
            <div className="product-search">
              <Search size={19} />

              <input
                ref={searchRef}
                type="search"
                placeholder="Search available insurance plans..."
                value={search}
                onChange={(event) => {
                  setSearch(event.target.value);
                  setShowSuggestions(true);
                }}
                onFocus={() => setShowSuggestions(true)}
                onKeyDown={(event) => {
                  if (event.key === "Escape") {
                    setShowSuggestions(false);
                  }

                  if (event.key === "Enter" && suggestions.length > 0) {
                    selectSuggestion(suggestions[0]);
                  }
                }}
                aria-label="Search available insurance plans"
                aria-expanded={showSuggestions && Boolean(search.trim())}
                aria-controls="product-search-suggestions"
              />

              {search && (
                <button
                  type="button"
                  className="search-clear-button"
                  onClick={clearSearch}
                  aria-label="Clear search"
                >
                  <X size={17} />
                </button>
              )}
            </div>

            {showSuggestions && search.trim() && (
              <div
                className="search-suggestions"
                id="product-search-suggestions"
                role="listbox"
              >
                <div className="suggestions-heading">
                  <span>Matching insurance plans</span>
                  <span>{suggestions.length} suggestions</span>
                </div>

                {suggestions.length > 0 ? (
                  suggestions.map((product) => {
                    const SuggestionIcon = getProductIcon(product.policyType);

                    return (
                      <button
                        type="button"
                        role="option"
                        aria-selected="false"
                        className="suggestion-item"
                        key={product.productCode}
                        onClick={() => selectSuggestion(product)}
                      >
                        <span className="suggestion-icon">
                          <SuggestionIcon size={19} />
                        </span>

                        <span className="suggestion-info">
                          <strong>{product.policyName}</strong>
                          <small>
                            {product.productCode} · {product.policyType}
                          </small>
                        </span>

                        <ArrowRight size={16} />
                      </button>
                    );
                  })
                ) : (
                  <div className="suggestions-empty">
                    <Search size={20} />
                    <span>No matching plans found.</span>
                  </div>
                )}
              </div>
            )}
          </div>

          <div className="product-filters" aria-label="Filter insurance plans">
            {productTypes.map((type) => (
              <button
                type="button"
                key={type}
                className={`filter-button ${
                  selectedType === type ? "active" : ""
                }`}
                onClick={() => setSelectedType(type)}
              >
                {type === "ALL" ? "All plans" : type}
              </button>
            ))}
          </div>
        </div>
      </section>

      {loading && (
        <div className="products-message">
          <RefreshCw className="spin-icon" size={28} />
          <p>Loading available insurance plans...</p>
        </div>
      )}

      {!loading && error && (
        <div className="products-message error-message">
          <ShieldCheck size={32} />
          <h3>Unable to load insurance plans</h3>
          <p>{error}</p>
          <button className="primary-button" onClick={fetchProducts}>
            <RefreshCw size={16} />
            Try again
          </button>
        </div>
      )}

      {!loading && !error && products.length === 0 && (
        <div className="products-message">
          <ShieldCheck size={36} />
          <h3>No insurance plans available</h3>
          <p>Please check again later for available insurance products.</p>
        </div>
      )}

      {!loading && !error && products.length > 0 && (
        <>
          <div className="products-results-heading">
            <div>
              <h2>Available insurance plans</h2>
              <p>
                Showing <strong>{filteredProducts.length}</strong> of{" "}
                <strong>{products.length}</strong> plans
              </p>
            </div>

            <span className="products-results-label">
              Choose a plan to register
              <ChevronDown size={15} />
            </span>
          </div>

          {filteredProducts.length > 0 ? (
            <div className="product-grid">
              {filteredProducts.map((product) => {
                const ProductIcon = getProductIcon(product.policyType);

                return (
                  <article
                    className="product-card"
                    key={product.productCode}
                  >
                    <div className="product-card-top">
                      <div className="product-icon">
                        <ProductIcon size={25} />
                      </div>

                      <span className="product-type">
                        {product.policyType}
                      </span>
                    </div>

                    <span className="product-code">
                      {product.productCode}
                    </span>

                    <h3>{product.policyName}</h3>

                    <div className="product-coverage">
                      <span>Sum insured</span>
                      <strong>{formatCurrency(product.sumInsured)}</strong>
                    </div>

                    <div className="product-details">
                      <div>
                        <CalendarDays size={17} />
                        <span>{formatTerm(product.policyTermMonths)}</span>
                      </div>

                      <div>
                        <Wallet size={17} />
                        <span>{product.premiumFrequency}</span>
                      </div>
                    </div>

                    <div className="product-premium">
                      <span>Premium amount</span>
                      <strong>{formatCurrency(product.premiumAmount)}</strong>
                      <small>
                        per {product.premiumFrequency?.toLowerCase()} period
                      </small>
                    </div>

                    <button
                      type="button"
                      className="register-product-button"
                      onClick={() => openRegistration(product)}
                    >
                      Register Now
                      <ArrowRight size={17} />
                    </button>
                  </article>
                );
              })}
            </div>
          ) : (
            <div className="products-message">
              <Search size={32} />
              <h3>No matching insurance plans</h3>
              <p>Try another search or choose a different category.</p>
              <button
                className="primary-button"
                onClick={() => {
                  setSearch("");
                  setSelectedType("ALL");
                }}
              >
                View all plans
              </button>
            </div>
          )}
        </>
      )}

      {registrationProduct && (
        <div
          className="registration-modal-backdrop"
          onMouseDown={(event) => {
            if (event.target === event.currentTarget) {
              closeRegistration();
            }
          }}
        >
          <section
            className="registration-modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="registration-modal-title"
          >
            <header className="registration-modal-header">
              <div className="registration-modal-title">
                <span>
                  <ShieldCheck size={15} />
                  HEALTHDEKHO POLICY REGISTRATION
                </span>

                <h2 id="registration-modal-title">
                  Complete your registration
                </h2>

                <p>
                  Review your details before confirming your selected policy.
                </p>
              </div>

              <button
                type="button"
                className="registration-modal-close"
                onClick={closeRegistration}
                aria-label="Close registration popup"
              >
                <X size={21} />
              </button>
            </header>

            <div className="registration-modal-content">
              <PolicyRegistrationPage
                productCode={registrationProduct.productCode}
                onClose={closeRegistration}
              />
            </div>
          </section>
        </div>
      )}
    </div>
  );
}

export default AvailableProductsPage;