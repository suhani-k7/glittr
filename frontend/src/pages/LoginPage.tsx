import { useState, type SyntheticEvent } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { api } from '../api';
import { useAuth } from '../auth';
import { useAction } from '../useAction';

export default function LoginPage() {
  const { user, signIn } = useAuth();
  const location = useLocation();
  const [isNew, setIsNew] = useState(false);
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const { busy, error, run } = useAction();

  // After logging in, go back to the page that asked for it (for example the cart).
  if (user) return <Navigate to={location.state?.from ?? '/'} replace />;

  function submit(event: SyntheticEvent) {
    event.preventDefault();
    void run(async () => signIn(isNew ? await api.register(email, password, fullName) : await api.login(email, password)));
  }

  return (
    <form className="narrow" onSubmit={submit}>
      <h1>{isNew ? 'Create account' : 'Log in'}</h1>
      {isNew && (
        <label>
          Full name
          <input value={fullName} onChange={(e) => setFullName(e.target.value)} autoComplete="name" maxLength={100} required />
        </label>
      )}
      <label>
        Email
        <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} autoComplete="email" required />
      </label>
      <label>
        Password
        <input
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          autoComplete={isNew ? 'new-password' : 'current-password'}
          minLength={isNew ? 8 : undefined}
          required
        />
      </label>
      {error && <p className="error" role="alert">{error}</p>}
      <button className="primary" disabled={busy}>{isNew ? 'Create account' : 'Log in'}</button>
      <button type="button" className="link" onClick={() => setIsNew(!isNew)}>
        {isNew ? 'I already have an account' : 'Create a new account'}
      </button>
    </form>
  );
}
