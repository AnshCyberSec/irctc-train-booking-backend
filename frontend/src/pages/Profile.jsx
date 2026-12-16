import { useAuth } from '../hooks/useAuth';
import { useToast } from '../hooks/useToast';
import { useNavigate } from 'react-router-dom';
import { Button } from '../components/common/Button';
import { Badge } from '../components/common/Badge';
import { ROUTES } from '../utils/constants';

export const Profile = () => {
  const { user, logout } = useAuth();
  const { showSuccess } = useToast();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    showSuccess('Logged out successfully');
    navigate(ROUTES.HOME);
  };

  return (
    <div className="max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="max-w-2xl mx-auto">
        <h1 className="font-display text-2xl font-bold text-[var(--color-text-primary)] mb-6">
          Profile
        </h1>

        <div className="glass-card p-6 mb-6">
          <div className="flex items-center gap-4 mb-6">
            <div className="w-20 h-20 rounded-full bg-[var(--color-accent)] flex items-center justify-center text-[var(--color-text-inverse)] font-display font-bold text-3xl">
              {user?.fullName?.charAt(0)?.toUpperCase() || 'U'}
            </div>
            <div>
              <h2 className="font-display text-xl font-bold text-[var(--color-text-primary)]">
                {user?.fullName}
              </h2>
              <div className="mt-1">
                <Badge color={user?.role === 'ADMIN' ? 'accent' : 'info'} size="sm">
                  {user?.role}
                </Badge>
              </div>
            </div>
          </div>

          <div className="space-y-4">
            <div>
              <p className="text-xs text-[var(--color-text-muted)] mb-1">Email</p>
              <p className="text-[var(--color-text-primary)]">{user?.email}</p>
            </div>
            <div>
              <p className="text-xs text-[var(--color-text-muted)] mb-1">Phone</p>
              <p className="text-[var(--color-text-primary)]">{user?.phone}</p>
            </div>
          </div>
        </div>

        <div className="flex gap-3">
          <Button variant="secondary" onClick={() => navigate(ROUTES.MY_BOOKINGS)} fullWidth>
            My Bookings
          </Button>
          <Button variant="danger" onClick={handleLogout} fullWidth>
            Logout
          </Button>
        </div>
      </div>
    </div>
  );
};