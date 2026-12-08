const API_BASE = import.meta.env.VITE_API_BASE_URL || '';
export const BACKEND_ORIGIN = import.meta.env.VITE_BACKEND_ORIGIN || 'http://localhost:8080';

export class ApiRequestError extends Error {
  constructor({ status, code, message, fieldErrors = {}, path = '' }) {
    super(message || 'Request failed');
    this.name = 'ApiRequestError';
    this.status = status;
    this.code = code || 'REQUEST_ERROR';
    this.fieldErrors = fieldErrors;
    this.path = path;
  }
}

export function getStoredToken() {
  return localStorage.getItem('erp_jwt') || '';
}

export function setStoredToken(token) {
  if (token) {
    localStorage.setItem('erp_jwt', token);
  } else {
    localStorage.removeItem('erp_jwt');
  }
}

export async function apiRequest(path, options = {}) {
  const token = getStoredToken();
  const headers = {
    Accept: 'application/json',
    ...(options.body ? { 'Content-Type': 'application/json' } : {}),
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...(options.headers || {}),
  };

  let response;
  try {
    response = await fetch(`${API_BASE}${path}`, {
      ...options,
      headers,
    });
  } catch {
    throw new ApiRequestError({
      status: 0,
      code: 'NETWORK_ERROR',
      message: 'Unable to reach the Academic ERP backend server. Please verify Spring Boot is running on port 8080.',
      path,
    });
  }

  const contentType = response.headers.get('content-type') || '';
  const data = contentType.includes('application/json')
    ? await response.json().catch(() => null)
    : null;

  if (!response.ok) {
    throw new ApiRequestError({
      status: response.status,
      code: data?.code || `HTTP_${response.status}`,
      message: data?.message || `Request failed with HTTP ${response.status}.`,
      fieldErrors: data?.fieldErrors || {},
      path: data?.path || path,
    });
  }

  return data;
}
