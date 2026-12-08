import React from 'react';
import { AlertCircle, X } from 'lucide-react';

export function ErrorAlert({ error, onDismiss }) {
  if (!error) return null;

  const status = error.status;
  const code = error.code;
  const message = error.message || (typeof error === 'string' ? error : 'An error occurred.');
  const fieldErrors = error.fieldErrors || {};
  const fieldEntries = Object.entries(fieldErrors);

  return (
    <div className="alert alert-error" role="alert">
      <AlertCircle size={20} style={{ flexShrink: 0, marginTop: 2 }} />
      <div style={{ flex: 1 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '0.2rem' }}>
          {status ? <span className="badge badge-danger">HTTP {status}</span> : null}
          {code ? <span className="badge badge-neutral">{code}</span> : null}
        </div>
        <div style={{ fontWeight: 600, fontSize: '0.92rem' }}>{message}</div>
        {fieldEntries.length > 0 && (
          <ul style={{ margin: '0.45rem 0 0 1.1rem', padding: 0, fontSize: '0.84rem' }}>
            {fieldEntries.map(([field, msg]) => (
              <li key={field}>
                <strong>{field}:</strong> {msg}
              </li>
            ))}
          </ul>
        )}
      </div>
      {onDismiss && (
        <button
          type="button"
          className="btn btn-sm btn-outline"
          onClick={onDismiss}
          aria-label="Dismiss error"
        >
          <X size={14} />
        </button>
      )}
    </div>
  );
}
