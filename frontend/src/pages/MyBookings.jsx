import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { bookingApi } from '../api/booking.api';
import { BookingCard } from '../components/booking/BookingCard';
import { Button } from '../components/common/Button';
import { Loader } from '../components/common/Loader';
import { EmptyState } from '../components/common/EmptyState';
import { Pagination } from '../components/common/Pagination';
import { Modal } from '../components/common/Modal';
import { useToast } from '../hooks/useToast';
import { extractErrorMessage } from '../utils/errorHandler';
import { BOOKING_STATUS, ROUTES } from '../utils/constants';

const statusFilters = [
  { value: '', label: 'All' },
  { value: BOOKING_STATUS.CONFIRMED, label: 'Confirmed' },
  { value: BOOKING_STATUS.CANCELLED, label: 'Cancelled' },
];

export const MyBookings = () => {
  const navigate = useNavigate();
  const { showSuccess, showError } = useToast();

  const [bookings, setBookings] = useState([]);
  const [statusFilter, setStatusFilter] = useState('');
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [cancelPnr, setCancelPnr] = useState(null);
  const [cancelling, setCancelling] = useState(false);

  useEffect(() => {
    fetchBookings(0);
  }, [statusFilter]);

  const fetchBookings = async (pageNumber) => {
    setLoading(true);
    try {
      const params = { page: pageNumber, size: 10 };
      if (statusFilter) params.status = statusFilter;
      const response = await bookingApi.getMyBookings(params);
      const data = response.data;
      setBookings(data.content || []);
      setTotalPages(data.totalPages || 0);
      setPage(pageNumber);
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  const handleConfirmCancel = async () => {
    if (!cancelPnr) return;
    setCancelling(true);
    try {
      await bookingApi.cancel(cancelPnr);
      showSuccess('Booking cancelled successfully');
      setCancelPnr(null);
      fetchBookings(page);
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setCancelling(false);
    }
  };

  return (
    <div className="max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="flex items-center justify-between mb-6">
        <div>
          <h1 className="font-display text-2xl font-bold text-[var(--color-text-primary)] mb-1">
            My Bookings
          </h1>
          <p className="text-sm text-[var(--color-text-secondary)]">
            View and manage your journeys
          </p>
        </div>
        <Button onClick={() => navigate(ROUTES.HOME)}>New Booking</Button>
      </div>

      <div className="flex gap-2 mb-6">
        {statusFilters.map((f) => (
          <button
            key={f.value}
            onClick={() => setStatusFilter(f.value)}
            className={`
              px-4 py-2 rounded-[var(--radius-md)] text-sm font-medium transition-all
              ${
                statusFilter === f.value
                  ? 'bg-[var(--color-accent)] text-[var(--color-text-inverse)]'
                  : 'bg-[var(--color-bg-secondary)] text-[var(--color-text-secondary)] border border-[var(--color-border-light)] hover:border-[var(--color-accent)]/50'
              }
            `}
          >
            {f.label}
          </button>
        ))}
      </div>

      {loading ? (
        <Loader text="Loading your bookings..." />
      ) : bookings.length === 0 ? (
        <EmptyState
          title="No bookings yet"
          description="Start by searching for trains to book your first ticket."
          actionLabel="Search Trains"
          onAction={() => navigate(ROUTES.HOME)}
        />
      ) : (
        <>
          <div className="space-y-4">
            {bookings.map((booking) => (
              <BookingCard
                key={booking.id}
                booking={booking}
                onCancel={(pnr) => setCancelPnr(pnr)}
              />
            ))}
          </div>
          <Pagination page={page} totalPages={totalPages} onPageChange={fetchBookings} />
        </>
      )}

      <Modal
        isOpen={!!cancelPnr}
        onClose={() => !cancelling && setCancelPnr(null)}
        title="Cancel Booking"
      >
        <p className="text-sm text-[var(--color-text-secondary)] mb-6">
          Are you sure you want to cancel booking{' '}
          <span className="font-mono font-semibold text-[var(--color-accent)]">{cancelPnr}</span>?
          This action cannot be undone.
        </p>
        <div className="flex gap-3 justify-end">
          <Button variant="secondary" onClick={() => setCancelPnr(null)} disabled={cancelling}>
            Keep Booking
          </Button>
          <Button variant="danger" onClick={handleConfirmCancel} loading={cancelling}>
            Cancel Booking
          </Button>
        </div>
      </Modal>
    </div>
  );
};