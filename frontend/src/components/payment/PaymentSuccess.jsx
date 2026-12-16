import { Link } from 'react-router-dom';
import { Button } from '../common/Button';
import { formatCurrency } from '../../utils/formatters';
import { ROUTES } from '../../utils/constants';

export const PaymentSuccess = ({ payment, pnr }) => {
  return (
    <div className="glass-card p-8 text-center animate-ticket-reveal">
      <div className="w-16 h-16 mx-auto mb-6 rounded-full bg-[var(--color-success-bg)] border-2 border-[var(--color-success)] flex items-center justify-center">
        <span className="text-3xl text-[var(--color-success)]">✓</span>
      </div>

      <h3 className="font-display text-2xl font-bold text-[var(--color-text-primary)] mb-2">
        Payment Successful
      </h3>
      <p className="text-sm text-[var(--color-text-secondary)] mb-6">
        Your booking is confirmed. Happy journey.
      </p>

      <div className="glass-card p-4 max-w-sm mx-auto mb-6 text-left space-y-2 text-sm">
        <div className="flex justify-between">
          <span className="text-[var(--color-text-secondary)]">PNR</span>
          <span className="font-mono font-semibold text-[var(--color-accent)]">{pnr}</span>
        </div>
        <div className="flex justify-between">
          <span className="text-[var(--color-text-secondary)]">Amount Paid</span>
          <span className="font-semibold text-[var(--color-text-primary)]">
            {formatCurrency(payment?.amount)}
          </span>
        </div>
        <div className="flex justify-between">
          <span className="text-[var(--color-text-secondary)]">Payment ID</span>
          <span className="font-mono text-xs text-[var(--color-text-primary)]">
            {payment?.paymentId}
          </span>
        </div>
      </div>

      <div className="flex gap-3 justify-center">
        <Link to={ROUTES.BOOKING_DETAILS.replace(':pnr', pnr)}>
          <Button variant="primary">View Booking</Button>
        </Link>
        <Link to={ROUTES.HOME}>
          <Button variant="secondary">Book Another</Button>
        </Link>
      </div>
    </div>
  );
};