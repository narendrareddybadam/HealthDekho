
import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  Sparkles,
  CalendarDays,
  Clock,
  ShieldCheck,
  Target,
  Bot,
  User,
  Send,
  RotateCcw,
  LoaderCircle,
  Paperclip,
  Check,
  HeartPulse,
  PiggyBank,
  Shield,
  ArrowRight,
  Lightbulb,
} from "lucide-react";
import api from "../../services/api";
import "./RecommendationsPage.css";

const initialFormData = {
  dateOfBirth: "",
  insuranceGoalsAndPreferences: "",
  preferredPolicyTerm: "",
  insuranceType: "",
};

const policyTerms = [
  "5 years",
  "10 years",
  "15 years",
  "20 years",
  "25 years",
  "30 years",
];

const insuranceTypes = [
  {
    value: "TERM",
    label: "Term Insurance",
    description: "Financial protection for your loved ones.",
    icon: Shield,
  },
  {
    value: "HEALTH",
    label: "Health Insurance",
    description: "Protection against medical expenses.",
    icon: HeartPulse,
  },
  {
    value: "SAVINGS",
    label: "Savings Insurance",
    description: "Protection with long-term savings benefits.",
    icon: PiggyBank,
  },
];

function RecommendationsPage() {
  const navigate = useNavigate();
  const messagesEndRef = useRef(null);

  const [formData, setFormData] = useState(initialFormData);
  const [messages, setMessages] = useState([
    {
      id: 1,
      sender: "bot",
      text: "Hello! Let's start with a few details. What would you like to tell me?",
    },
  ]);

  const [chatInput, setChatInput] = useState("");
  const [goalInput, setGoalInput] = useState("");
  const [activeAction, setActiveAction] = useState("");
  const [chatLoading, setChatLoading] = useState(false);
  const [profileLoading, setProfileLoading] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [result, setResult] = useState(null);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, chatLoading, profileLoading, activeAction]);

  const addMessage = (sender, text) => {
    setMessages((previous) => [
      ...previous,
      { id: Date.now() + Math.random(), sender, text },
    ]);
  };

  const formatDate = (value) => {
    if (!value) return "";
    const date = new Date(`${value}T00:00:00`);
    if (Number.isNaN(date.getTime())) return value;

    return date.toLocaleDateString("en-IN", {
      day: "2-digit",
      month: "long",
      year: "numeric",
    });
  };

  const extractDateOfBirth = (data) =>
    data?.dateOfBirth ||
    data?.customer?.dateOfBirth ||
    data?.profile?.dateOfBirth ||
    data?.data?.dateOfBirth ||
    data?.data?.customer?.dateOfBirth ||
    "";

  const sendToAi = async (messageText) => {
    const message = messageText.trim();
    if (!message || chatLoading) return;

    const history = messages.slice(-30).map((item) => ({
      role: item.sender === "user" ? "user" : "assistant",
      content: item.text,
    }));

    addMessage("user", message);
    setChatLoading(true);
    setError("");

    try {
      const response = await api.post(
        "/customer/recommendations/chat",
        { message, history }
      );

      const reply = response.data?.reply;

      if (!reply || !String(reply).trim()) {
        throw new Error("The AI assistant returned an empty response.");
      }

      addMessage("bot", String(reply).trim());
    } catch (err) {
      if (err.response?.status === 401) {
        sessionStorage.removeItem("accessToken");
        navigate("/login", { replace: true });
        return;
      }

      addMessage(
        "bot",
        err.response?.data?.message ||
          "I couldn't connect to the AI assistant right now. Please try again."
      );
    } finally {
      setChatLoading(false);
    }
  };

  const handleSendMessage = (event) => {
    event.preventDefault();
    const message = chatInput.trim();

    if (!message || chatLoading) return;

    setChatInput("");
    setActiveAction("");
    sendToAi(message);
  };

  const handleQuickAction = async (action) => {
    if (chatLoading || profileLoading || loading) return;

    setActiveAction(action);

    if (action === "dob") {
      addMessage("user", "Show my registered date of birth");

      if (formData.dateOfBirth) {
        addMessage(
          "bot",
          `Your registered date of birth is ${formatDate(
            formData.dateOfBirth
          )}. I've added it to your recommendation preferences.`
        );
        return;
      }

      setProfileLoading(true);

      try {
        const response = await api.get("/customer/profile");
        const dob = extractDateOfBirth(response.data);

        if (!dob) {
          addMessage(
            "bot",
            "I couldn't find your date of birth in your customer profile. Please check your registered profile."
          );
          return;
        }

        const normalizedDob = String(dob).slice(0, 10);

        setFormData((previous) => ({
          ...previous,
          dateOfBirth: normalizedDob,
        }));

        addMessage(
          "bot",
          `I retrieved your registered date of birth: ${formatDate(
            normalizedDob
          )}. I've added it to your preferences.`
        );
      } catch (err) {
        if (err.response?.status === 401) {
          sessionStorage.removeItem("accessToken");
          navigate("/login", { replace: true });
          return;
        }

        addMessage(
          "bot",
          err.response?.data?.message ||
            "I couldn't retrieve your date of birth. Please try again."
        );
      } finally {
        setProfileLoading(false);
      }

      return;
    }

    const prompts = {
      term: {
        user: "I would like to choose my preferred policy term.",
        bot: "How long would you prefer your insurance coverage to last? Please choose one of the options below.",
      },
      type: {
        user: "I would like to choose an insurance type.",
        bot: "Which type of insurance are you interested in?",
      },
      goals: {
        user: "I would like to share my insurance goals.",
        bot: "Tell me about your insurance goals, family protection needs, budget or other preferences.",
      },
    };

    addMessage("user", prompts[action].user);
    addMessage("bot", prompts[action].bot);
  };

  const selectTerm = (term) => {
    setFormData((previous) => ({
      ...previous,
      preferredPolicyTerm: term,
    }));

    setActiveAction("");
    setResult(null);
    sendToAi(`My preferred policy term is ${term}.`);
  };

  const selectInsuranceType = (type) => {
    setFormData((previous) => ({
      ...previous,
      insuranceType: type.value,
    }));

    setActiveAction("");
    setResult(null);
    sendToAi(`I am interested in ${type.label}.`);
  };

  const saveGoals = () => {
    const goals = goalInput.trim();

    if (!goals) return;

    setFormData((previous) => ({
      ...previous,
      insuranceGoalsAndPreferences: goals,
    }));

    setGoalInput("");
    setActiveAction("");
    setResult(null);
    sendToAi(goals);
  };

  const handleGenerateRecommendations = async () => {
    setError("");
    setResult(null);

    const hasInput = Object.values(formData).some(
      (value) => value.trim() !== ""
    );

    if (!hasInput) {
      setError("Please select at least one preference before generating recommendations.");
      return;
    }

    setLoading(true);
    addMessage("user", "Generate my insurance recommendations");
    addMessage(
      "bot",
      "I'm checking your preferences against the eligible insurance products. Please wait..."
    );

    try {
      const payload = Object.fromEntries(
        Object.entries(formData).filter(([, value]) => value.trim() !== "")
      );

      const response = await api.post(
        "/customer/recommendations",
        payload
      );

      setResult(response.data);

      addMessage(
        "bot",
        `Your recommendations are ready! I found ${
          response.data.recommendations?.length || 0
        } eligible insurance plan(s). You can review them below.`
      );
    } catch (err) {
      if (err.response?.status === 401) {
        sessionStorage.removeItem("accessToken");
        navigate("/login", { replace: true });
        return;
      }

      setError(
        err.response?.data?.message ||
          "Unable to generate recommendations. Please review your preferences and try again."
      );

      addMessage(
        "bot",
        "I couldn't generate your recommendations this time. Please check your preferences and try again."
      );
    } finally {
      setLoading(false);
    }
  };

  const resetConversation = () => {
    setFormData(initialFormData);
    setMessages([
      {
        id: Date.now(),
        sender: "bot",
        text: "Hello! Let's start with a few details. What would you like to tell me?",
      },
    ]);
    setChatInput("");
    setGoalInput("");
    setActiveAction("");
    setError("");
    setResult(null);
  };

  const formatCurrency = (amount) =>
    new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 2,
    }).format(Number(amount));

  const formatTerm = (months) => {
    const years = Math.floor(months / 12);
    const remainingMonths = months % 12;

    if (years && remainingMonths) {
      return `${years} years ${remainingMonths} months`;
    }

    if (years) return `${years} years`;
    return `${remainingMonths} months`;
  };

  const selectedCount = Object.values(formData).filter(
    (value) => value.trim() !== ""
  ).length;

  return (
    <div className="recommendations-page chatbot-recommendations-page">
      <div className="recommendation-heading">
        <div>
          <span className="page-eyebrow">
            <Sparkles size={15} /> SMART INSURANCE PLANNING
          </span>
          <h1>AI Insurance Assistant</h1>
          <p>
            Talk to HealthDekho AI and discover insurance plans that match your needs.
          </p>
        </div>
      </div>

      <section className="chatbot-card">
        <div className="chatbot-header">
          <div className="chatbot-avatar">
            <Bot size={23} />
          </div>

          <div className="chatbot-header-info">
            <h2>HealthDekho AI</h2>
            <span>Your personal insurance assistant</span>
          </div>

          <span className="chatbot-online-status">
            <span className="chatbot-online-dot" />
            Online
          </span>

          <button
            type="button"
            className="chatbot-reset-button"
            onClick={resetConversation}
            disabled={loading || chatLoading || profileLoading}
            title="Start a new conversation"
          >
            <RotateCcw size={15} />
          </button>
        </div>

        <div className="chatbot-welcome">
          <Sparkles size={32} />
          <h2>Hi! How can I help you today?</h2>
          <p>
            Let's find an insurance plan that matches your needs. Ask me
            anything about your insurance requirements.
          </p>
        </div>

        <div className="chatbot-messages" aria-live="polite">
          {messages.map((message) => (
            <div
              key={message.id}
              className={`chat-message ${
                message.sender === "user" ? "user-message" : "assistant-message"
              }`}
            >
              <div className="chat-message-avatar">
                {message.sender === "user" ? (
                  <User size={15} />
                ) : (
                  <Bot size={15} />
                )}
              </div>

              <div className="chat-message-content">
                <span className="chat-sender-name">
                  {message.sender === "user" ? "You" : "HealthDekho AI"}
                </span>
                <div className="chat-message-bubble">{message.text}</div>
              </div>
            </div>
          ))}

          {(chatLoading || profileLoading) && (
            <div className="chat-message assistant-message">
              <div className="chat-message-avatar">
                <Bot size={15} />
              </div>
              <div className="chat-message-content">
                <span className="chat-sender-name">HealthDekho AI</span>
                <div className="chat-message-bubble chat-loading-bubble">
                  <LoaderCircle size={15} className="spinning-icon" />
                  {profileLoading ? "Retrieving your profile..." : "Thinking..."}
                </div>
              </div>
            </div>
          )}

          {activeAction === "term" && (
            <div className="chat-inline-options">
              <p>Choose your preferred policy term</p>
              <div className="chat-term-options">
                {policyTerms.map((term) => (
                  <button
                    type="button"
                    key={term}
                    onClick={() => selectTerm(term)}
                    disabled={chatLoading}
                    className={
                      formData.preferredPolicyTerm === term ? "selected" : ""
                    }
                  >
                    {term}
                    {formData.preferredPolicyTerm === term && <Check size={14} />}
                  </button>
                ))}
              </div>
            </div>
          )}

          {activeAction === "type" && (
            <div className="chat-inline-options">
              <p>Choose your insurance type</p>
              <div className="chat-type-options">
                {insuranceTypes.map((type) => {
                  const TypeIcon = type.icon;

                  return (
                    <button
                      type="button"
                      key={type.value}
                      onClick={() => selectInsuranceType(type)}
                      disabled={chatLoading}
                      className={
                        formData.insuranceType === type.value ? "selected" : ""
                      }
                    >
                      <span className="chat-type-option-icon">
                        <TypeIcon size={19} />
                      </span>
                      <span>
                        <strong>{type.label}</strong>
                        <small>{type.description}</small>
                      </span>
                      {formData.insuranceType === type.value && <Check size={16} />}
                    </button>
                  );
                })}
              </div>
            </div>
          )}

          {activeAction === "goals" && (
            <div className="chat-inline-options chat-goals-panel">
              <p>Tell me about your insurance goals</p>
              <textarea
                value={goalInput}
                onChange={(event) => setGoalInput(event.target.value)}
                placeholder="Describe your family needs, budget, protection goals or savings plans..."
                maxLength={2000}
                rows={3}
              />
              <div className="chat-goals-footer">
                <small>{goalInput.length}/2000</small>
                <button
                  type="button"
                  onClick={saveGoals}
                  disabled={!goalInput.trim() || chatLoading}
                >
                  Send <Send size={14} />
                </button>
              </div>
            </div>
          )}

          <div ref={messagesEndRef} />
        </div>

        <div className="chatbot-quick-actions">
          <div className="chat-quick-actions-heading">Quick actions</div>

          <div className="chat-quick-actions-list">
            <button
              type="button"
              onClick={() => handleQuickAction("dob")}
              disabled={loading || chatLoading || profileLoading}
              className={formData.dateOfBirth ? "completed" : ""}
            >
              <span className="quick-action-icon dob-icon">
                <CalendarDays size={17} />
              </span>
              <span>DOB</span>
            </button>

            <button
              type="button"
              onClick={() => handleQuickAction("term")}
              disabled={loading || chatLoading || profileLoading}
              className={formData.preferredPolicyTerm ? "completed" : ""}
            >
              <span className="quick-action-icon term-icon">
                <Clock size={17} />
              </span>
              <span>Term</span>
            </button>

            <button
              type="button"
              onClick={() => handleQuickAction("type")}
              disabled={loading || chatLoading || profileLoading}
              className={formData.insuranceType ? "completed" : ""}
            >
              <span className="quick-action-icon type-icon">
                <ShieldCheck size={17} />
              </span>
              <span>Type</span>
            </button>

            <button
              type="button"
              onClick={() => handleQuickAction("goals")}
              disabled={loading || chatLoading || profileLoading}
              className={formData.insuranceGoalsAndPreferences ? "completed" : ""}
            >
              <span className="quick-action-icon goals-icon">
                <Target size={17} />
              </span>
              <span>Goals</span>
            </button>
          </div>
        </div>

        <form className="chatbot-composer" onSubmit={handleSendMessage}>
          <div className="chat-composer-label">Message composer</div>

          <div className="chat-composer-input-row">
            <input
              type="text"
              value={chatInput}
              onChange={(event) => setChatInput(event.target.value)}
              placeholder="Type your message..."
              maxLength={2000}
              aria-label="Type your message to HealthDekho AI"
              disabled={chatLoading || loading}
            />

            <button
              type="button"
              className="chat-attachment-button"
              title="Attachments are not available yet"
              disabled
              aria-label="Attachments unavailable"
            >
              <Paperclip size={16} />
            </button>

            <button
              type="submit"
              className="chat-composer-send"
              disabled={!chatInput.trim() || chatLoading || loading}
              aria-label="Send message"
            >
              {chatLoading ? (
                <LoaderCircle size={17} className="spinning-icon" />
              ) : (
                <Send size={17} />
              )}
            </button>
          </div>
        </form>

        <div className="chatbot-bottom-actions">
          <span>{selectedCount}/4 preferences selected</span>

          <button
            type="button"
            className="generate-recommendations-button"
            onClick={handleGenerateRecommendations}
            disabled={loading || chatLoading || profileLoading}
          >
            {loading ? (
              <>
                <LoaderCircle size={16} className="spinning-icon" />
                Generating...
              </>
            ) : (
              <>
                <Sparkles size={16} />
                Generate Recommendations
                <ArrowRight size={15} />
              </>
            )}
          </button>
        </div>

        {error && (
          <div className="recommendation-error chatbot-error" role="alert">
            {error}
          </div>
        )}
      </section>

      {result && (
        <section className="recommendation-results">
          <div className="results-heading">
            <div>
              <span className="page-eyebrow">
                <Lightbulb size={15} /> PERSONALIZED RESULTS
              </span>
              <h2>Your Recommended Insurance Plans</h2>
              <p>
                Saved Recommendation IDs: {result.recommendationIds?.join(", ") || "Not returned"}
                {result.calculatedAge != null &&
                  ` · Calculated Age: ${result.calculatedAge} years`}
              </p>
            </div>

            <span className="results-count">
              {result.recommendations?.length || 0} Plans
            </span>
          </div>

          {result.recommendations?.length > 0 ? (
            <div className="recommendation-table-wrapper">
              <table className="recommendation-table">
                <thead>
                  <tr>
                    <th>Product Code</th>
                    <th>Policy Name</th>
                    <th>Policy Type</th>
                    <th>Policy Term</th>
                    <th>Sum Insured</th>
                    <th>Premium Frequency</th>
                    <th>Premium Amount</th>
                    <th>Recommendation Reason</th>
                    <th>Suitability</th>
                    <th>Action</th>
                  </tr>
                </thead>

                <tbody>
                  {result.recommendations.map((product) => (
                    <tr key={product.productCode}>
                      <td className="product-code">{product.productCode}</td>
                      <td className="product-name">{product.policyName}</td>
                      <td>{product.policyType}</td>
                      <td>{formatTerm(product.termMonths)}</td>
                      <td>{formatCurrency(product.sumInsured)}</td>
                      <td>{product.premiumFrequency}</td>
                      <td className="premium-amount">
                        {formatCurrency(product.premiumAmount)}
                      </td>
                      <td className="recommendation-reason">
                        {product.recommendationReason}
                      </td>
                      <td>
                        <span
                          className={`suitability-badge ${product.suitability?.toLowerCase()}`}
                        >
                          {product.suitability}
                        </span>
                      </td>
                      <td>
                        <button
                          type="button"
                          className="recommendation-register-button"
                          onClick={() =>
                            navigate(
                              `/register?productCode=${encodeURIComponent(
                                product.productCode
                              )}`
                            )
                          }
                        >
                          Register <ArrowRight size={14} />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <div className="recommendation-empty">
              <ShieldCheck size={35} />
              <h3>No eligible recommendations found</h3>
              <p>
                Try changing your preferences or providing additional
                information.
              </p>
            </div>
          )}
        </section>
      )}
    </div>
  );
}

export default RecommendationsPage;
