import React from 'react';
import { useLocation } from 'react-router-dom';
import { AlertTriangle, BookOpen, CalendarDays, GraduationCap, ShieldCheck, Users } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { ErrorAlert } from '../components/ErrorAlert';

export function LoginPage() {
  const { authConfig, startGoogleLogin } = useAuth();
  const location = useLocation();
  const oauthError = location.state?.oauthError || null;

  return (
    <div className="login-split-page">
      <section className="login-hero">
        <img
          src="/images/iiitb-campus.jpg"
          alt="IIIT Bangalore Campus"
          className="login-hero-bg"
        />
        <div className="login-hero-overlay" />
        <div className="login-hero-content">
          <div className="hero-pill">
            <CalendarDays size={15} />
            IIIT Bangalore · Academic ERP
          </div>
          <h1 className="hero-title">Faculty Teaching Schedule &amp; Course Roster Portal</h1>
          <p className="hero-subtitle">
            View your weekly classroom timetable, specialisation tracks, room allocations, and enrolled student rosters in one place.
          </p>
          <div className="hero-features">
            <div className="hero-feature-item">
              <CalendarDays size={16} />
              <span>Weekly Timetable &amp; Room Allocations</span>
            </div>
            <div className="hero-feature-item">
              <BookOpen size={16} />
              <span>Course Specialisations &amp; Credits</span>
            </div>
            <div className="hero-feature-item">
              <Users size={16} />
              <span>Live Enrolled Student Rosters &amp; CSV Export</span>
            </div>
          </div>
        </div>
      </section>

      <section className="login-form-pane">
        <div className="login-card">
          <div className="login-logo-header">
            <img
              src="/images/iiitb-logo-full.png"
              alt="International Institute of Information Technology Bangalore"
              className="login-full-logo"
            />
          </div>

          <h2 style={{ margin: '0 0 0.35rem', fontSize: '1.3rem', color: 'var(--text)' }}>
            Sign in to Academic ERP
          </h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', margin: '0 0 1.35rem' }}>
            Continue with your institutional Google account to access your dashboard.
          </p>

          {oauthError && <ErrorAlert error={oauthError} />}

          {!authConfig.backendReachable ? (
            <div className="alert alert-error" style={{ marginBottom: '1.1rem' }}>
              <AlertTriangle size={18} style={{ flexShrink: 0, marginTop: 2 }} />
              <div style={{ fontSize: '0.85rem' }}>
                <strong>Backend Server Offline:</strong> Cannot reach Spring Boot on port <code>8080</code>. Start the backend server before signing in.
              </div>
            </div>
          ) : (
            !authConfig.googleOAuthConfigured && (
              <div className="alert alert-warning" style={{ marginBottom: '1.1rem' }}>
                <AlertTriangle size={18} style={{ flexShrink: 0, marginTop: 2 }} />
                <div style={{ fontSize: '0.85rem' }}>
                  <strong>Google Sign-In Not Configured:</strong> Add <code>GOOGLE_CLIENT_ID</code> and{' '}
                  <code>GOOGLE_CLIENT_SECRET</code> to your backend <code>.env</code> configuration.
                </div>
              </div>
            )
          )}

          <button type="button" className="google-btn" onClick={startGoogleLogin}>
            <svg width="20" height="20" viewBox="0 0 24 24" aria-hidden="true">
              <path
                fill="#4285F4"
                d="M23.745 12.27c0-.7-.06-1.4-.19-2.07H12v4.51h6.6c-.29 1.52-1.14 2.82-2.4 3.68v3.05h3.88c2.27-2.09 3.665-5.17 3.665-9.17Z"
              />
              <path
                fill="#34A853"
                d="M12 24c3.24 0 5.95-1.08 7.93-2.91l-3.88-3.05c-1.08.72-2.45 1.16-4.05 1.16-3.12 0-5.77-2.11-6.72-4.96H1.29v3.14C3.26 21.3 7.31 24 12 24Z"
              />
              <path
                fill="#FBBC05"
                d="M5.28 14.24c-.24-.72-.38-1.49-.38-2.24s.14-1.52.38-2.24V6.62H1.29C.47 8.24 0 10.06 0 12s.47 3.76 1.29 5.38l3.99-3.14Z"
              />
              <path
                fill="#EA4335"
                d="M12 4.75c1.77 0 3.35.61 4.6 1.8l3.42-3.42C17.95 1.19 15.24 0 12 0 7.31 0 3.26 2.7 1.29 6.62l3.99 3.14c.95-2.85 3.6-4.96 6.72-4.96Z"
              />
            </svg>
            Continue with Google
          </button>

          <div className="login-role-footer">
            <span className="role-hint">
              <GraduationCap size={14} color="#004a8f" />
              Faculty · Timetables &amp; Student Rosters
            </span>
            <span className="role-hint">
              <ShieldCheck size={14} color="#6b21a8" />
              Admin · Scheduling &amp; Access Control
            </span>
          </div>
        </div>
      </section>
    </div>
  );
}
