import React from 'react';
import { Link } from 'react-router-dom';
import { ShieldAlert } from 'lucide-react';
import { Navbar } from '../components/Navbar';
import { useAuth } from '../context/AuthContext';

export function UnauthorizedPage() {
  const { user } = useAuth();
  const homePath = user?.role === 'ADMIN' ? '/admin/dashboard' : '/faculty/timetable';

  return (
    <div className="app-shell">
      <Navbar />
      <main className="container" style={{ maxWidth: 640, marginTop: '3rem' }}>
        <div className="card" style={{ textAlign: 'center', padding: '2.5rem 1.5rem' }}>
          <ShieldAlert size={44} color="#dc2626" style={{ marginBottom: '0.75rem' }} />
          <div style={{ marginBottom: '0.5rem' }}>
            <span className="badge badge-danger">HTTP 403 · FORBIDDEN</span>
          </div>
          <h1 style={{ margin: '0.25rem 0 0.5rem', fontSize: '1.4rem' }}>Access Denied</h1>
          <p style={{ color: 'var(--text-muted)', marginBottom: '1.5rem' }}>
            Your current role (<strong>{user?.role || 'UNKNOWN'}</strong>) is not authorized to view this page.
          </p>
          <Link to={homePath} className="btn btn-primary">
            Return to My Workspace
          </Link>
        </div>
      </main>
    </div>
  );
}
