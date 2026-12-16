import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';
import { useToast } from '../../hooks/useToast';
import { Button } from '../common/Button';
import { ROUTES } from '../../utils/constants';

export const Navbar = () => {
  const { isAuthenticated, user, isAdmin, logout } = useAuth();
  const { showSuccess } = useToast();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    showSuccess('Logged out successfully');
    navigate(ROUTES.HOME);
  };

  return (
    <nav className="sticky top-0 z-[var(--z-sticky)] h-[var(--navbar-height)] border-b border-[var(--color-border)] bg-[var(--color-bg-primary)]/80 backdrop-blur-xl">
      <div className="max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 h-full flex items-center justify-between">
        <Link to={ROUTES.HOME} className="flex items-center gap-2 group">
          <div className="w-9 h-9 rounded-[var(--radius-md)] bg-[var(--color-accent)] flex items-center justify-center text-[var(--color-text-inverse)] font-display font-bold text-lg">
            R
          </div>
          <span className="font-display font-bold text-lg text-[var(--color-text-primary)] group-hover:text-[var(--color-accent)] transition-colors">
            RailYatra
          </span>
        </Link>

        <div className="hidden md:flex items-center gap-6">
          <Link
            to={ROUTES.HOME}
            className="text-sm font-medium text-[var(--color-text-secondary)] hover:text-[var(--color-accent)] transition-colors"
          >
            Search Trains
          </Link>
          <Link
            to={ROUTES.PNR_STATUS}
            className="text-sm font-medium text-[var(--color-text-secondary)] hover:text-[var(--color-accent)] transition-colors"
          >
            PNR Status
          </Link>
          {isAuthenticated && (
            <Link
              to={ROUTES.MY_BOOKINGS}
              className="text-sm font-medium text-[var(--color-text-secondary)] hover:text-[var(--color-accent)] transition-colors"
            >
              My Bookings
            </Link>
          )}
          {isAdmin && (
            <Link
              to={ROUTES.ADMIN_DASHBOARD}
              className="text-sm font-medium text-[var(--color-text-secondary)] hover:text-[var(--color-accent)] transition-colors"
            >
              Admin
            </Link>
          )}
        </div>

        <div className="flex items-center gap-3">
          {isAuthenticated ? (
            <>
              <Link
                to={ROUTES.PROFILE}
                className="hidden sm:flex items-center gap-2 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-text-primary)] transition-colors"
              >
                <span className="w-8 h-8 rounded-full bg-[var(--color-bg-elevated)] flex items-center justify-center text-xs font-medium">
                  {user?.fullName?.charAt(0)?.toUpperCase() || 'U'}
                </span>
                <span className="hidden lg:inline">{user?.fullName}</span>
              </Link>
              <Button variant="secondary" size="sm" onClick={handleLogout}>
                Logout
              </Button>
            </>
          ) : (
            <>
              <Link to={ROUTES.LOGIN}>
                <Button variant="ghost" size="sm">Login</Button>
              </Link>
              <Link to={ROUTES.REGISTER}>
                <Button variant="primary" size="sm">Register</Button>
              </Link>
            </>
          )}
        </div>
      </div>
    </nav>
  );
};