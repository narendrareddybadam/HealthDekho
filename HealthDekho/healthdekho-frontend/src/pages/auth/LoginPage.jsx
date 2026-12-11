
import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";

import {
  ShieldCheck,
  Eye,
  EyeOff,
  LockKeyhole,
  Mail,
  ArrowRight,
  HeartPulse,
  FileText,
  Sparkles,
  CheckCircle2,
  Activity,
  Heart,
  Bot,
  Shield,
} from "lucide-react";

import api from "../../services/api";
import "./LoginPage.css";

// Four carousel slides
const slides = [
  {
    tag: "YOUR HEALTH. OUR PRIORITY.",
    title: "Your health deserves",
    highlight: "better protection.",
    description:
      "Explore insurance options that help protect you and your family.",
    icon: HeartPulse,
    illustration: "health",
    points: ["Family protection", "Health coverage"],
  },
  {
    tag: "INSURANCE MADE SIMPLE",
    title: "Insurance made",
    highlight: "simple.",
    description:
      "Compare plans, understand coverage and manage your policies in one place.",
    icon: FileText,
    illustration: "insurance",
    points: ["Easy comparison", "Simple management"],
  },
  {
    tag: "SMART RECOMMENDATIONS",
    title: "Find the right plan",
    highlight: "with smart guidance.",
    description:
      "Get helpful recommendations based on your needs.",
    icon: Sparkles,
    illustration: "ai",
    points: ["Smart guidance", "Helpful suggestions"],
  },
  {
    tag: "YOUR PRIVACY MATTERS",
    title: "Your information",
    highlight: "stays protected.",
    description:
      "Enjoy a secure and reliable insurance experience.",
    icon: LockKeyhole,
    illustration: "security",
    points: ["Secure access", "Privacy matters"],
  },
];

// Illustration component
function SlideIllustration({ type }) {
  return (
    <div className={`slide-artwork artwork-${type}`}>

      <div className="artwork-glow" />

      {type === "health" && (
        <>
          <div className="art-orbit orbit-one" />
          <div className="art-orbit orbit-two" />

          <div className="art-main-icon">
            <ShieldCheck size={100} strokeWidth={1.4} />
          </div>

          <div className="art-floating floating-one">
            <HeartPulse size={29} />
          </div>

          <div className="art-floating floating-two">
            <Heart size={27} />
          </div>

          <div className="art-floating floating-three">
            <Activity size={27} />
          </div>
        </>
      )}

      {type === "insurance" && (
        <>
          <div className="art-orbit orbit-one" />

          <div className="insurance-3d-card">
            <div className="insurance-card-heading">
              <ShieldCheck size={25} />
              <strong>HealthDekho</strong>
            </div>

            <div className="insurance-line" />

            <span>YOUR INSURANCE</span>
            <h3>Health Protection</h3>

            <div className="insurance-card-bottom">
              <FileText size={24} />
              <div>
                <strong>Policy management</strong>
                <small>Simple and convenient</small>
              </div>
            </div>
          </div>

          <div className="art-floating floating-one">
            <FileText size={26} />
          </div>

          <div className="art-floating floating-two">
            <CheckCircle2 size={27} />
          </div>
        </>
      )}

      {type === "ai" && (
        <>
          <div className="art-orbit orbit-one" />

          <div className="ai-3d-robot">
            <div className="robot-antenna" />

            <div className="robot-face">
              <span />
              <span />
            </div>

            <div className="robot-smile" />

            <Bot className="robot-bottom-icon" size={23} />
          </div>

          <div className="art-floating floating-one">
            <Sparkles size={27} />
          </div>

          <div className="art-floating floating-two">
            <HeartPulse size={27} />
          </div>

          <div className="art-floating floating-three">
            <CheckCircle2 size={27} />
          </div>
        </>
      )}

      {type === "security" && (
        <>
          <div className="art-orbit orbit-one" />
          <div className="art-orbit orbit-two" />

          <div className="security-3d-shield">
            <ShieldCheck size={105} strokeWidth={1.4} />
            <LockKeyhole size={31} className="security-lock" />
          </div>

          <div className="art-floating floating-one">
            <CheckCircle2 size={28} />
          </div>

          <div className="art-floating floating-two">
            <Shield size={27} />
          </div>
        </>
      )}

    </div>
  );
}

function LoginPage() {
  const navigate = useNavigate();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  // Carousel state
  const [activeSlide, setActiveSlide] = useState(0);
  const [isPaused, setIsPaused] = useState(false);

  // Automatic horizontal carousel
  useEffect(() => {
    if (isPaused) return;

    const interval = setInterval(() => {
      setActiveSlide((previous) => (previous + 1) % slides.length);
    }, 4000);

    return () => clearInterval(interval);
  }, [isPaused]);

  // Login authentication
  const handleLogin = async (event) => {
    event.preventDefault();
    setError("");

    if (!email.trim() || !password) {
      setError("Please enter your email and password.");
      return;
    }

    setLoading(true);

    try {
      const response = await api.post("/auth/login", {
        email: email.trim(),
        password,
      });

      sessionStorage.setItem(
        "accessToken",
        response.data.accessToken
      );

      navigate("/dashboard");
    } catch (err) {
      if (err.response?.status === 401) {
        setError("Invalid email or password. Please try again.");
      } else if (err.response?.status === 400) {
        setError("Please check your email and password.");
      } else if (!err.response) {
        setError(
          "Unable to connect to the server. Please try again later."
        );
      } else {
        setError("Something went wrong. Please try again.");
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-page">

      {/* LEFT SIDE - HORIZONTAL CAROUSEL */}

      <section className="login-visual">

        <div className="login-brand">
          <div className="login-brand-icon">
            <ShieldCheck size={27} />
          </div>

          <span>HealthDekho</span>
        </div>

        <div
          className="carousel-container"
          onMouseEnter={() => setIsPaused(true)}
          onMouseLeave={() => setIsPaused(false)}
          onFocus={() => setIsPaused(true)}
          onBlur={(event) => {
            if (!event.currentTarget.contains(event.relatedTarget)) {
              setIsPaused(false);
            }
          }}
          aria-label="HealthDekho features"
        >

          <div
            className="carousel-track"
            style={{
              transform: `translateX(-${activeSlide * 100}%)`,
            }}
          >

            {slides.map((slide, index) => {
              const TagIcon = slide.icon;

              return (
                <div
                  className="carousel-slide"
                  key={slide.illustration}
                  aria-hidden={activeSlide !== index}
                >

                  <div className="slide-content">

                    <div className="slide-tag">
                      <TagIcon size={16} />
                      {slide.tag}
                    </div>

                    <h1>
                      {slide.title}
                      <br />
                      <span>{slide.highlight}</span>
                    </h1>

                    <p className="slide-description">
                      {slide.description}
                    </p>

                    <SlideIllustration
                      type={slide.illustration}
                    />

                    <div className="slide-benefits">
                      {slide.points.map((point) => (
                        <div key={point}>
                          <CheckCircle2 size={15} />
                          <span>{point}</span>
                        </div>
                      ))}
                    </div>

                  </div>

                </div>
              );
            })}

          </div>

        </div>

        {/* Carousel indicators */}

        <div className="carousel-controls">

          <div className="carousel-dots">
            {slides.map((slide, index) => (
              <button
                key={slide.illustration}
                type="button"
                className={`carousel-dot ${
                  activeSlide === index ? "active" : ""
                }`}
                onClick={() => setActiveSlide(index)}
                aria-label={`Show slide ${index + 1}`}
                aria-current={
                  activeSlide === index ? "true" : undefined
                }
              />
            ))}
          </div>

          <span className="carousel-status">
            {activeSlide + 1} / {slides.length}
          </span>

        </div>

        <div className="visual-footer">
          <span>Simple. Secure. Customer-focused.</span>
          <span>MADE FOR YOUR WELLNESS</span>
        </div>

      </section>

      {/* RIGHT SIDE - LOGIN FORM */}

      <section className="login-form-section">

        <div className="login-form-wrapper">

          <div className="mobile-login-brand">
            <ShieldCheck size={29} />
            <strong>HealthDekho</strong>
          </div>

          <div className="login-heading">

            <span className="login-eyebrow">
              WELCOME BACK
            </span>

            <h2>Sign in to your account</h2>

            <p>Enter your credentials to continue.</p>

          </div>

          <form
            onSubmit={handleLogin}
            className="login-form"
          >

            <div className="field-group">

              <label htmlFor="email">
                Email address
              </label>

              <div className="input-wrapper">
                <Mail size={19} />

                <input
                  id="email"
                  type="email"
                  placeholder="Enter your registered email"
                  value={email}
                  onChange={(event) =>
                    setEmail(event.target.value)
                  }
                  autoComplete="email"
                  required
                />
              </div>

            </div>

            <div className="field-group">

              <label htmlFor="password">
                Password
              </label>

              <div className="input-wrapper">

                <LockKeyhole size={19} />

                <input
                  id="password"
                  type={showPassword ? "text" : "password"}
                  placeholder="Enter your password"
                  value={password}
                  onChange={(event) =>
                    setPassword(event.target.value)
                  }
                  autoComplete="current-password"
                  required
                />

                <button
                  type="button"
                  className="password-toggle"
                  onClick={() =>
                    setShowPassword(!showPassword)
                  }
                  aria-label={
                    showPassword ? "Hide password" : "Show password"
                  }
                >
                  {showPassword ? (
                    <EyeOff size={19} />
                  ) : (
                    <Eye size={19} />
                  )}
                </button>

              </div>

            </div>

            {error && (
              <div className="login-error" role="alert">
                {error}
              </div>
            )}

            <button
              type="submit"
              className="login-submit"
              disabled={loading}
            >
              {loading ? (
                <>
                  <span className="login-spinner" />
                  Signing you in...
                </>
              ) : (
                <>
                  Sign in
                  <ArrowRight size={19} />
                </>
              )}
            </button>

          </form>

          <div className="login-security">
            <LockKeyhole size={15} />
            Your account is protected with secure authentication.
          </div>

          <p className="login-copyright">
            © 2026 HealthDekho. All rights reserved.
          </p>

        </div>

      </section>

    </div>
  );
}

export default LoginPage;
