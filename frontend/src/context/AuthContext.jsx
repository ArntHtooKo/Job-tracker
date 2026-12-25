import { createContext, useState, useContext } from 'react';
import apiClient from '../api/client';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  // Check if a token exists on load (basic check)
  const [user, setUser] = useState(() =>
    localStorage.getItem('token') ? { loggedIn: true } : null
  );
  const loading = false;

  const login = async (email, password) => {
    const response = await apiClient.post('/auth/login', { email, password });
    localStorage.setItem('token', response.data.token);
    setUser({ loggedIn: true });
  };

  const logout = () => {
    localStorage.removeItem('token');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, logout, loading }}>
      {!loading && children}
    </AuthContext.Provider>
  );
};

// Exported next to the provider on purpose; the lint rule is for fast refresh only.
// eslint-disable-next-line react-refresh/only-export-components
export const useAuth = () => useContext(AuthContext);