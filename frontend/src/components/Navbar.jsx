import React from 'react';
import { LogOut, ShieldCheck, GraduationCap } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export function Navbar() {
  const { user, logout } = useAuth();

  return (
    <header className="navbar">
      <div className="navbar-brand">
        <div className="brand-logo-wrap">
          <img
            src="/images/iiitb-logo-compact.png"
            alt="IIIT Bangalore Logo"
            className="brand-logo-img"
          />
        </div>
        <div>
          <p className="brand-title">IIIT Bangalore · Academic ERP</p>
          <p className="brand-subtitle">Faculty Timetable &amp; Course Roster Portal</p>
        </div>
      </div>

      {user && (
        <div className="navbar-user">
          <span className={`badge ${user.role === 'ADMIN' ? 'badge-admin' : 'badge-faculty'}`}>
            {user.role === 'ADMIN' ? <ShieldCheck size={13} /> : <GraduationCap size={13} />}
            {user.role === 'ADMIN' ? 'Admin' : 'Faculty'}
          </span>
          <div className="user-meta">
            <div className="user-name">{user.fullName}</div>
            <div className="user-email">
              {user.email}
              {user.departmentName ? ` · ${user.departmentName}` : ''}
            </div>
          </div>
          <button type="button" className="btn btn-outline btn-sm" onClick={logout}>
            <LogOut size={15} />
            Sign out
          </button>
        </div>
      )}
    </header>
  );
}
