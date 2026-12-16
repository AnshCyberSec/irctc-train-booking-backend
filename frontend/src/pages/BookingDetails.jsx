import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { pnrApi } from '../api/pnr.api';
import { bookingApi } from '../api/booking.api';
import { Badge } from '../components/common/Badge';
import { Button } from '../components/common/Button';
import { Loader } from '../components/common/Loader';
import { Modal } from '../components/common/Modal';
import { useToast } from '../hooks/useToast';
import { extractErrorMessage } from '../utils/errorHandler';
import { formatDate, formatDateTime, formatCurrency } from '../utils/formatters';
import { BOOKING_STATUS_CONFIG, ROUTES } from '../utils/constants';

export const BookingDetails = () => {
  const { pnr } = useParams();
  const navigate = useNavigate();
  const { showSuccess, showError } = useToast();

  const [booking, setBooking] = useState(null);
  const [loading, setLoading] = useState(true);
  const [confirmCancel, setConfirmCancel] = useState(false);
  const [cancelling, setCancelling] = useState(false);

  useEffect(() => {
    fetchBooking();
  }, [pnr]);

  const fetchBooking = async () => {
    setLoading(true);
    try {
      const response = await pnrApi.getStatus(pnr);
      setBooking(response.data);
    } catch (err) {
      showError(extractErrorMessage(err));
      navigate(ROUTES.MY_BOOKINGS);
    } finally {
      setLoading(false);
    }
  };

  const handleCancel = async () => {
    setCancelling(true);
    try {
      await bookingApi.cancel(pnr);
      showSuccess('Booking cancelled successfully');
      setConfirmCancel(false);
      fetchBooking();
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setCancelling(false);
    }
  };

  if (loading) return <Loader text="Loading booking details..." />;
  if (!booking) return null;

  const statusConfig = BOOKING_STATUS_CONFIG[booking.status] || {
    label: booking.status,
    color: 'neutral',
  };
  const isCancellable = booking.status === 'CONFIRMED';

  return (
    <div className="max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="max-w-3xl mx-auto">
        <div className="glass-card p-6 mb-6">
          <div className="flex items-start justify-between mb-6">
            <div>
              <p className="text-xs text-[var(--color-text-muted)] uppercase tracking-wider mb-1">
                PNR
              </p>
              <p className="font-mono font-bold text-3xl text-[var(--color-accent)]">
                {booking.pnr}
              </p>
            </div>
            <Badge color={statusConfig.color} size="lg" dot>
              {statusConfig.label}
            </Badge>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-5">
            <div>
              <p className="text-xs text-[var(--color-text-muted)] mb-1">Train</p>
              <p className="font-medium text-[var(--color-text-primary)]">
                {booking.trainNumber}
              </p>
              <p className="text-sm text-[var(--color-text-secondary)]">
                {booking.trainName}
              </p>
            </div>
            <div>
              <p className="text-xs text-[var(--color-text-muted)] mb-1">Journey Date</p>
              <p className="font-medium text-[var(--color-text-primary)]">
                {formatDate(booking.journeyDate)}
              </p>
            </div>
            <div>
              <p className="text-xs text-[var(--color-text-muted)] mb-1">From</p>
              <p className="font-mono font-semibold text-[var(--color-accent)]">
                {booking.sourceCode}
              </p>
            </div>
            <div>
              <p className="text-xs text-[var(--color-text-muted)] mb-1">To</p>
              <p className="font-mono font-semibold text-[var(--color-accent)]">
                {booking.destinationCode}
              </p>
            </div>
            <div>
              <p className="text-xs text-[var(--color-text-muted)] mb-1">Booked At</p>
              <p className="text-sm text-[var(--color-text-primary)]">
                {formatDateTime(booking.bookedAt)}
              </p>
            </div>
            <div>
              <p className="text-xs text-[var(--color-text-muted)] mb-1">Total Fare</p>
              <p className="font-display font-bold text-lg text-[var(--color-accent)]">
                {formatCurrency(booking.totalFare)}
              </p>
            </div>
          </div>
        </div>

        <div className="glass-card p-6 mb-6">
          <h2 className="font-display text-lg font-semibold text-[var(--color-text-primary)] mb-4">
            Passengers
          </h2>
          <div className="space-y-3">
            {(booking.passengers || []).map((p, index) => (
              <div
                key={index}
                className="flex items-center justify-between p-4 rounded-[var(--radius-md)] bg-[var(--color-bg-secondary)] border border-[var(--color-border-light)]"
              >
                <div>
                  <p className="font-medium text-[var(--color-text-primary)]">
                    {p.name}
                  </p>
                  <p className="text-sm text-[var(--color-text-muted)]">
                    {p.age} years · {p.gender}
                  </p>
                </div>
                <div className="text-right">
                  <p className="font-mono font-semibold text-[var(--color-accent)]">
                    {p.coach}-{p.seatNumber}
                  </p>
                  <p className="text-xs text-[var(--color-text-muted)]">
                    Coach / Seat
                  </p>
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="flex gap-3 justify-end">
          <Button variant="secondary" onClick={() => navigate(ROUTES.MY_BOOKINGS)}>
            Back to Bookings
          </Button>
          {isCancellable && (
            <Button variant="danger" onClick={() => setConfirmCancel(true)}>
              Cancel Booking
            </Button>
          )}
        </div>
      </div>

      <Modal
        isOpen={confirmCancel}
        onClose={() => !cancelling && setConfirmCancel(false)}
        title="Cancel Booking"
      >
        <p className="text-sm text-[var(--color-text-secondary)] mb-6">
          Are you sure you want to cancel this booking? This action cannot be undone.
        </p>
        <div className="flex gap-3 justify-end">
          <Button
            variant="secondary"
            onClick={() => setConfirmCancel(false)}
            disabled={cancelling}
          >
            Keep Booking
          </Button>
          <Button variant="danger" onClick={handleCancel} loading={cancelling}>
            Confirm Cancel
          </Button>
        </div>
      </Modal>
    </div>
  );
};