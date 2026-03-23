const API = 'http://localhost:8083/api';
export const tokenKey = 'app-token';

export async function request(path, options = {}) {
  const token = localStorage.getItem(tokenKey);
  const res = await fetch(`${API}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { 'X-Auth-Token': token } : {}),
      ...(options.headers || {})
    },
    ...options
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || 'Request failed');
  }
  return res.headers.get('content-type')?.includes('application/json') ? res.json() : res.text();
}
