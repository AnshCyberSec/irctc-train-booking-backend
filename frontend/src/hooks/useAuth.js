import { useAuthContext } from '../context/AuthContext';

export const useAuth = () => {
  const { user, accessToken, isAuthenticated, isInitializing, login, register, logout } = useAuthContext();
  return {
    user,
    accessToken,
    isAuthenticated,
    isInitializing,
    isAdmin: user?.role === 'ADMIN',
    login,
    register,
    logout,
  };
};