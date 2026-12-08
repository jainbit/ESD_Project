import React, { useEffect } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export function OAuthCallbackPage() {
  const location = useLocation();
  const navigate = useNavigate();
  const { completeOAuthLogin } = useAuth();

  useEffect(() => {
    const hashParams = new URLSearchParams(location.hash.replace(/^#/, ''));
    const queryParams = new URLSearchParams(location.search);

    const token = hashParams.get('token');
    const errorCode = queryParams.get('error');
    const errorMessage = queryParams.get('message');

    if (errorCode) {
      navigate('/login', {
        replace: true,
        state: {
          oauthError: {
            status: 403,
            code: errorCode,
            message: errorMessage || 'Google authentication failed.',
          },
        },
      });
      return;
    }

    if (!token) {
      navigate('/login', {
        replace: true,
        state: {
          oauthError: {
            status: 401,
            code: 'MISSING_TOKEN',
            message: 'No authentication token was returned from Google OAuth callback.',
          },
        },
      });
      return;
    }

    completeOAuthLogin(token)
      .then((profile) => {
        if (profile.role === 'ADMIN') {
          navigate('/admin/dashboard', { replace: true });
        } else {
          navigate('/faculty/timetable', { replace: true });
        }
      })
      .catch((err) => {
        navigate('/login', {
          replace: true,
          state: {
            oauthError: {
              status: err.status || 401,
              code: err.code || 'AUTH_FAILED',
              message: err.message || 'Unable to verify your session.',
            },
          },
        });
      });
  }, [location, navigate, completeOAuthLogin]);

  return (
    <div className="login-page">
      <div className="login-card" style={{ textAlign: 'center' }}>
        <h2 style={{ marginTop: 0 }}>Completing Google Sign-In...</h2>
        <p style={{ color: 'var(--text-muted)', marginBottom: 0 }}>
          Verifying your Academic ERP role and loading your workspace.
        </p>
      </div>
    </div>
  );
}
