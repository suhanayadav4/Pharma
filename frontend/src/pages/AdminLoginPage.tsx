import { useState, type FormEvent } from 'react';
import axios from 'axios';
import api from '../api/client';

interface Props {
  onAuthenticated: (name: string, role: string) => void;
}

export default function AdminLoginPage({ onAuthenticated }: Props) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const submit = async (event: FormEvent) => {
    event.preventDefault();
    setLoading(true);
    setError('');

    try {
      const loginResponse = await api.post('/auth/login', { email, password });
      const loginData = loginResponse.data?.data;
      const role = loginData?.roles?.[0]?.replace('ROLE_', '') || '';

      if (!loginData?.token || role !== 'SYSTEM_ADMIN') {
        setError('This account does not have system-administrator access.');
        return;
      }

      localStorage.setItem('pharmaguard_token', loginData.token);
      localStorage.setItem('pharmaguard_name', loginData.fullName || 'Administrator');
      localStorage.setItem('pharmaguard_role', 'SYSTEM_ADMIN');

      onAuthenticated(loginData.fullName || 'Administrator', 'SYSTEM_ADMIN');
    } catch (requestError: unknown) {
      setError(axios.isAxiosError(requestError)
        ? requestError.response?.data?.message || 'Administrator sign-in failed.'
        : 'Administrator sign-in failed.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="admin-login-page">
      <section className="admin-login-card" aria-labelledby="admin-login-title">
        <div className="admin-login-brand">
          <span className="brand-mark">PG</span>
          <div><strong>PharmaGuard</strong><small>360 Risk Platform</small></div>
        </div>
        <div className="admin-login-heading">
          <span className="eyebrow">Restricted access</span>
          <h1 id="admin-login-title">Administrator sign in</h1>
          <p>Sign in with your system-administrator email and password.</p>
        </div>
        {error && <div className="alert error">{error}</div>}
        <form onSubmit={submit} className="admin-login-form">
          <label>
            Email address
            <input
              type="email"
              value={email}
              onChange={event => setEmail(event.target.value)}
              autoComplete="username"
              placeholder="admin@company.com"
              required
            />
          </label>
          <label>
            Password
            <input
              type="password"
              value={password}
              onChange={event => setPassword(event.target.value)}
              autoComplete="current-password"
              placeholder="Enter password"
              required
            />
          </label>
          <button className="primary-button" disabled={loading}>
            {loading ? 'Verifying access…' : 'Open admin panel'}
          </button>
        </form>
        <a className="admin-login-back" href="/">← Back to PharmaGuard</a>
      </section>
    </main>
  );
}
