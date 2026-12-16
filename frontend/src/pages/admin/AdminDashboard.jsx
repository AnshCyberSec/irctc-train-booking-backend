import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { trainApi } from '../../api/train.api';
import { AdminStatsCard } from '../../components/admin/AdminStatsCard';
import { Sidebar } from '../../components/layout/Sidebar';
import { Loader } from '../../components/common/Loader';
import { Button } from '../../components/common/Button';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage } from '../../utils/errorHandler';
import { ROUTES } from '../../utils/constants';

export const AdminDashboard = () => {
  const { showError } = useToast();
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchStats();
  }, []);

  const fetchStats = async () => {
    setLoading(true);
    try {
      const response = await trainApi.getAll({ page: 0, size: 1 });
      const total = response.data?.totalElements || 0;
      setStats({ totalTrains: total });
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex">
      <Sidebar />

      <div className="flex-1 max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="font-display text-2xl font-bold text-[var(--color-text-primary)] mb-1">
              Admin Dashboard
            </h1>
            <p className="text-sm text-[var(--color-text-secondary)]">
              Manage trains, routes, and schedules
            </p>
          </div>
          <Link to={ROUTES.ADMIN_TRAIN_FORM}>
            <Button>+ Add Train</Button>
          </Link>
        </div>

        {loading ? (
          <Loader text="Loading stats..." />
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            <AdminStatsCard
              label="Total Trains"
              value={stats?.totalTrains || 0}
              icon="T"
              color="accent"
            />
            <AdminStatsCard
              label="Active Routes"
              value={stats?.totalTrains || 0}
              icon="R"
              color="success"
            />
            <AdminStatsCard
              label="System Status"
              value="Online"
              icon="O"
              color="info"
            />
          </div>
        )}

        <div className="mt-8 glass-card p-6">
          <h2 className="font-display font-semibold text-lg text-[var(--color-text-primary)] mb-4">
            Quick Actions
          </h2>
          <div className="flex flex-wrap gap-3">
            <Link to={ROUTES.ADMIN_TRAINS}>
              <Button variant="secondary">Manage Trains</Button>
            </Link>
            <Link to={ROUTES.ADMIN_TRAIN_FORM}>
              <Button variant="secondary">Create New Train</Button>
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
};