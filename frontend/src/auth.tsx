import { createContext, useContext, useEffect, useState, type ReactNode } from 'react';
import { setSessionExpiredHandler, setToken, type Session, type User } from './api';
import { readStored, writeStored } from './storage';

interface Auth {
  user: User | null;
  signIn: (session: Session) => void;
  signOut: () => void;
}

const AuthContext = createContext<Auth | null>(null);
const STORAGE_KEY = 'quickdrop.session';

export function AuthProvider({ children }: { children: ReactNode }) {
  // localStorage keeps you logged in after a refresh, but any script on the page could read it.
  // A production app would consider an HttpOnly cookie instead.
  const [session, setSession] = useState<Session | null>(() => {
    const stored = readStored<Session>(STORAGE_KEY);
    setToken(stored?.token ?? null);
    return stored;
  });

  function change(next: Session | null) {
    setToken(next?.token ?? null);
    writeStored(STORAGE_KEY, next);
    setSession(next);
  }

  useEffect(() => setSessionExpiredHandler(() => change(null)), []);

  return (
    <AuthContext.Provider value={{ user: session?.user ?? null, signIn: change, signOut: () => change(null) }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const auth = useContext(AuthContext);
  if (!auth) throw new Error('useAuth must be used inside AuthProvider');
  return auth;
}
