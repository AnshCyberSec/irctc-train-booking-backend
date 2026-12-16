import { Link } from 'react-router-dom';
import { Badge } from '../common/Badge';
import { formatDate, formatCurrency } from '../../utils/formatters';
import { BOOKING_STATUS_CONFIG, ROUTES } from '../../utils/constants';

export const BookingCard = ({ booking, onCancel }) => {
  const statusConfig = BOOKING_STATUS_CONFIG[booking.status] || { label: booking.status, color: 'neutral' };
  const isCancellable = booking.status === 'CONFIRMED';

  return (
    <div className="glass-card glass-card-hover p-5 transition-all">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div className="flex-1">
          <div className="flex items-center gap-3 mb-2">
            <span className="font-mono text-sm font-semibold text-[var(--color-accent)]">
              {booking.pnr}
            </span>
            <Badge color={statusConfig.color} size="sm" dot>
              {statusConfig.label}
            </Badge>
          </div>

          <h3 className="font-display font-semibold text-lg text-[var(--color-text-primary)] mb-1">
            {booking.trainName}
          </h3>

          <div className="flex flex-wrap gap-4 text-sm text-[var(--color-text-secondary)]">
            <span>
              {booking.trainNumber} · {booking.sourceCode} → {booking.destinationCode}
            </span>
            <span>{formatDate(booking.journeyDate)}</span>
            <span>{booking.passengers?.length || 0} passenger(s)</span>
          </div>
        </div>

        <div className="flex flex-col items-end gap-2">
          <span className="font-display font-bold text-lg text-[var(--color-accent)]">
            {formatCurrency(booking.totalFare)}
          </span>
          <div className="flex gap-2">
            <Link to={`${ROUTES.BOOKING_DETAILS.replace(':pnr', booking.pnr)}`}>
              <button className="px-3 py-1.5 text-xs font-medium rounded-[var(--radius-md)] border border-[var(--color-border-light)] text-[var(--color-text-secondary)] hover:border-[var(--color-accent)] hover:text-[var(--color-accent)] transition-colors">
                View Details
              </button>
            </Link>
            {isCancellable && onCancel && (
              <button
                onClick={() => onCancel(booking.pnr)}
                className="px-3 py-1.5 text-xs font-medium rounded-[var(--radius-md)] border border-[var(--color-error)]/30 text-[var(--color-error)] hover:bg-[var(--color-error-bg)] transition-colors"
              >
                Cancel
              </button>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};