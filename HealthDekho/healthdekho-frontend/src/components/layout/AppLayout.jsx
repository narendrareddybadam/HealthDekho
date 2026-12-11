
import { useEffect, useRef, useState } from "react";
import {
  LayoutDashboard,
  ShieldCheck,
  Sparkles,
  CreditCard,
  Search,
  Menu,
  X,
  Bell,
  UserCircle,
  LogOut,
  Compass,
} from "lucide-react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import api from "../../services/api";
import aiAssistantGif from "../../assets/ai-assistant.gif";
import "./AppLayout.css";

const navigation = [
  { label: "Dashboard", path: "/dashboard", icon: LayoutDashboard },
  { label: "Explore Plans", path: "/products", icon: Compass },
  { label: "AI Recommendations", path: "/recommendations", icon: Sparkles },
  { label: "Payments", path: "/payments", icon: CreditCard },
  { label: "Policy Search", path: "/policy-search", icon: Search },
];

function AppLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [profile, setProfile] = useState(null);
  const [globalSearch, setGlobalSearch] = useState("");
  const [myPolicies, setMyPolicies] = useState([]);
  const [searchFocused, setSearchFocused] = useState(false);
  const [policiesLoading, setPoliciesLoading] = useState(true);

  const searchContainerRef = useRef(null);
  const navigate = useNavigate();

  useEffect(() => {
    let cancelled = false;

    const fetchCustomerData = async () => {
      try {
        const [profileResponse, policiesResponse] = await Promise.all([
          api.get("/customer/profile"),
          api.get("/customer/policies/my-policies"),
        ]);

        if (cancelled) return;

        setProfile(profileResponse.data);

        const policiesData = policiesResponse.data;

        const policies = Array.isArray(policiesData)
          ? policiesData
          : Array.isArray(policiesData?.content)
            ? policiesData.content
            : [];

        setMyPolicies(policies);
      } catch (error) {
        if (cancelled) return;

        if (error.response?.status === 401) {
          sessionStorage.removeItem("accessToken");
          navigate("/login", { replace: true });
        } else {
          console.error("Unable to load customer data:", error);
        }
      } finally {
        if (!cancelled) {
          setPoliciesLoading(false);
        }
      }
    };

    fetchCustomerData();

    return () => {
      cancelled = true;
    };
  }, [navigate]);

  useEffect(() => {
    const handleOutsideClick = (event) => {
      if (
        searchContainerRef.current &&
        !searchContainerRef.current.contains(event.target)
      ) {
        setSearchFocused(false);
      }
    };

    document.addEventListener("mousedown", handleOutsideClick);

    return () => {
      document.removeEventListener("mousedown", handleOutsideClick);
    };
  }, []);

  const handleLogout = () => {
    sessionStorage.removeItem("accessToken");
    navigate("/login", { replace: true });
  };

  const closeSidebar = () => {
    setSidebarOpen(false);
  };

  const filteredPolicies = (() => {
    const query = globalSearch.trim().toLowerCase();

    if (!query) return myPolicies;

    const customerName = profile?.fullName?.toLowerCase() || "";

    if (customerName && customerName.includes(query)) {
      return myPolicies;
    }

    return myPolicies.filter((policy) => {
      const identifier = policy.policyIdentifier?.toLowerCase() || "";
      const policyName = policy.policyName?.toLowerCase() || "";
      const policyType = policy.policyType?.toLowerCase() || "";

      return (
        identifier.includes(query) ||
        policyName.includes(query) ||
        policyType.includes(query)
      );
    });
  })();

  const handleSelectPolicy = (policy) => {
    setGlobalSearch(policy.policyIdentifier);
    setSearchFocused(false);
  };

  const handleGlobalSearch = (event) => {
    event.preventDefault();

    const searchValue = globalSearch.trim();

    if (!searchValue) return;

    setSearchFocused(false);

    navigate(
      `/policy-search?search=${encodeURIComponent(searchValue)}`
    );
  };

  return (
    <div className="app-layout">
      {sidebarOpen && (
        <div
          className="sidebar-overlay"
          onClick={closeSidebar}
          aria-hidden="true"
        />
      )}

      <aside className={`sidebar ${sidebarOpen ? "sidebar-open" : ""}`}>
        <div className="brand">
          <div className="brand-icon">
            <ShieldCheck size={25} />
          </div>

          <div>
            <h2>HealthDekho</h2>
            <span>Insurance made simple</span>
          </div>

          <button
            className="mobile-close"
            type="button"
            onClick={closeSidebar}
            aria-label="Close navigation"
          >
            <X size={21} />
          </button>
        </div>

        <p className="nav-heading">MENU</p>

        <nav className="navigation" aria-label="Main navigation">
          {navigation.map((item) => {
            const Icon = item.icon;

            return (
              <NavLink
                key={item.label}
                to={item.path}
                end={item.path === "/dashboard"}
                className={({ isActive }) =>
                  `nav-item ${isActive ? "active" : ""}`
                }
                onClick={closeSidebar}
              >
                <Icon size={19} />
                <span>{item.label}</span>
              </NavLink>
            );
          })}
        </nav>

        <div className="sidebar-bottom">
          {/* Animated AI Assistant - Image Only */}
          <button
            type="button"
            className="ai-animation-launcher"
            onClick={() => navigate("/recommendations")}
            aria-label="Open AI Recommendations Chatbot"
            title="Open AI Assistant"
          >
            <img
              src={aiAssistantGif}
              alt="AI Assistant"
              className="ai-animation-image"
            />
          </button>

          <button
            type="button"
            className="nav-item logout-item"
            onClick={handleLogout}
          >
            <LogOut size={19} />
            <span>Logout</span>
          </button>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <button
            className="menu-toggle"
            type="button"
            onClick={() => setSidebarOpen(true)}
            aria-label="Open navigation"
          >
            <Menu size={23} />
          </button>

          <div className="topbar-welcome">
            <span>Welcome to HealthDekho</span>
            <small>Your insurance, simplified.</small>
          </div>

          <form
            className="global-policy-search"
            onSubmit={handleGlobalSearch}
            role="search"
            ref={searchContainerRef}
          >
            <Search size={19} className="global-search-icon" />

            <input
              type="search"
              value={globalSearch}
              onChange={(event) => setGlobalSearch(event.target.value)}
              onFocus={() => setSearchFocused(true)}
              placeholder="Search your policies..."
              aria-label="Search your registered policies"
              aria-expanded={searchFocused}
              aria-controls="global-policy-suggestions"
              autoComplete="off"
            />

            <button
              type="submit"
              className="global-search-submit"
              disabled={!globalSearch.trim()}
              aria-label="Search policies"
              title="Search policies"
            >
              <Search size={17} />
            </button>

            {searchFocused && (
              <div
                className="global-search-dropdown"
                id="global-policy-suggestions"
              >
                <div className="global-search-dropdown-heading">
                  <span>
                    {globalSearch.trim()
                      ? "MATCHING REGISTERED POLICIES"
                      : "YOUR REGISTERED POLICIES"}
                  </span>

                  <small>
                    {filteredPolicies.length}{" "}
                    {filteredPolicies.length === 1
                      ? "policy"
                      : "policies"}
                  </small>
                </div>

                {policiesLoading ? (
                  <div className="global-search-empty">
                    Loading your policies...
                  </div>
                ) : filteredPolicies.length > 0 ? (
                  <div className="global-search-results">
                    {filteredPolicies.map((policy) => (
                      <button
                        key={policy.policyIdentifier}
                        type="button"
                        className="global-search-option"
                        onMouseDown={(event) => {
                          event.preventDefault();
                          handleSelectPolicy(policy);
                        }}
                      >
                        <div className="global-search-option-icon">
                          <ShieldCheck size={18} />
                        </div>

                        <div className="global-search-option-details">
                          <strong>{policy.policyIdentifier}</strong>
                          <span>
                            {policy.policyName || "Registered Policy"}
                          </span>
                        </div>

                        <span className="global-search-option-type">
                          {policy.policyType || "Policy"}
                        </span>
                      </button>
                    ))}
                  </div>
                ) : (
                  <div className="global-search-empty">
                    {myPolicies.length === 0
                      ? "You don't have any registered policies yet."
                      : "No matching registered policies found."}
                  </div>
                )}

                {!policiesLoading && filteredPolicies.length > 0 && (
                  <div className="global-search-dropdown-footer">
                    Select a policy to fill the search field.
                  </div>
                )}
              </div>
            )}
          </form>

          <div className="topbar-actions">
            <button
              className="icon-button"
              type="button"
              aria-label="Notifications"
            >
              <Bell size={20} />
            </button>

            <div className="profile">
              <UserCircle size={32} />

              <div className="profile-details">
                <strong>{profile?.fullName || "Loading..."}</strong>
                <small>{profile?.email || "Customer"}</small>
              </div>
            </div>
          </div>
        </header>

        <section className="page-content">
          <Outlet />
        </section>
      </main>
    </div>
  );
}

export default AppLayout;
