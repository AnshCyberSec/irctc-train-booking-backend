import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { trainApi } from '../../api/train.api';
import { Sidebar } from '../../components/layout/Sidebar';
import { Button } from '../../components/common/Button';
import { Badge } from '../../components/common/Badge';
import { Loader } from '../../components/common/Loader';
import { EmptyState } from '../../components/common/EmptyState';
import { Pagination } from '../../components/common/Pagination';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage } from '../../utils/errorHandler';
import { formatTime } from '../../utils/formatters';
import { ROUTES } from '../../utils/constants';

export const AdminTrains = () => {
  const { showSuccess, showError } = useToast();
  const [trains, setTrains] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    fetchTrains(0);
  }, []);

  const fetchTrains = async (pageNumber) => {
    setLoading(true);
    try {
      const response = await trainApi.getAll({ page: pageNumber, size: 10 });
      const data = response.data;
      setTrains(data.content || []);
      setTotalPages(data.totalPages || 0);
      setPage(pageNumber);
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  const handleDeactivate = async (trainId) => {
    try {
      await trainApi.deactivate(trainId);
      showSuccess('Train deactivated');
      fetchTrains(page);
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  return (
    <div className="flex">
      <Sidebar />

      <div className="flex-1 max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="flex items-center justify-between mb-6">
          <div>
            <h1 className="font-display text-2xl font-bold text-[var(--color-text-primary)] mb-1">
              Trains
            </h1>
            <p className="text-sm text-[var(--color-text-secondary)]">
              Manage all trains in the system
            </p>
          </div>
          <Link to={ROUTES.ADMIN_TRAIN_FORM}>
            <Button>+ Add Train</Button>
          </Link>
        </div>

        {loading ? (
          <Loader text="Loading trains..." />
        ) : trains.length === 0 ? (
          <EmptyState
            title="No trains yet"
            description="Create your first train to start accepting bookings."
            actionLabel="Add Train"
            onAction={() => window.location.href = ROUTES.ADMIN_TRAIN_FORM}
          />
        ) : (
          <>
            <div className="glass-card overflow-hidden">
              <table className="w-full">
                <thead className="bg-[var(--color-bg-secondary)] border-b border-[var(--color-border)]">
                  <tr>
                    <th className="text-left px-4 py-3 text-xs font-semibold text-[var(--color-text-muted)] uppercase">
                      Train
                    </th>
                    <th className="text-left px-4 py-3 text-xs font-semibold text-[var(--color-text-muted)] uppercase">
                      Route
                    </th>
                    <th className="text-left px-4 py-3 text-xs font-semibold text-[var(--color-text-muted)] uppercase">
                      Timing
                    </th>
                    <th className="text-left px-4 py-3 text-xs font-semibold text-[var(--color-text-muted)] uppercase">
                      Status
                    </th>
                    <th className="text-right px-4 py-3 text-xs font-semibold text-[var(--color-text-muted)] uppercase">
                      Actions
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {trains.map((train) => (
                    <tr
                      key={train.id}
                      className="border-b border-[var(--color-border)] last:border-0 hover:bg-[var(--color-bg-secondary)]/50 transition-colors"
                    >
                      <td className="px-4 py-3">
                        <div>
                          <p className="font-mono text-sm font-semibold text-[var(--color-accent)]">
                            {train.trainNumber}
                          </p>
                          <p className="text-sm text-[var(--color-text-primary)]">
                            {train.trainName}
                          </p>
                        </div>
                      </td>
                      <td className="px-4 py-3 text-sm text-[var(--color-text-secondary)]">
                        {train.source} → {train.destination}
                      </td>
                      <td className="px-4 py-3 text-sm text-[var(--color-text-secondary)]">
                        {formatTime(train.departureTime)} - {formatTime(train.arrivalTime)}
                      </td>
                      <td className="px-4 py-3">
                        <Badge color={train.active ? 'success' : 'error'} size="sm" dot>
                          {train.active ? 'Active' : 'Inactive'}
                        </Badge>
                      </td>
                      <td className="px-4 py-3 text-right">
                        <div className="flex gap-2 justify-end">
                          <Link
                            to={ROUTES.ADMIN_TRAIN_EDIT.replace(':trainId', train.id)}
                          >
                            <Button variant="ghost" size="sm">Edit</Button>
                          </Link>
                          {train.active && (
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={() => handleDeactivate(train.id)}
                            >
                              Deactivate
                            </Button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination page={page} totalPages={totalPages} onPageChange={fetchTrains} />
          </>
        )}
      </div>
    </div>
  );
};