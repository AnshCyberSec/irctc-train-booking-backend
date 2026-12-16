import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { paymentApi } from '../api/payment.api';
import { PaymentMethod } from '../components/payment/PaymentMethod';
import { PaymentProcessing } from '../components/payment/PaymentProcessing';
import { BookingTimeline } from '../components/booking/BookingTimeline';
import { Button } from '../components/common/Button';
import { useToast } from '../hooks/useToast';
import { extractErrorMessage } from '../utils/errorHandler';
import { generateIdempotencyKey } from '../utils/validators';
import { formatCurrency, formatDate } from '../utils/formatters';
import { ROUTES } from '../utils/constants';

export const PaymentPage = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const { showSuccess, showError } = useToast();

  const { booking } = location.state || {};

  const [method, setMethod] = useState('card');
  const [processing, setProcessing] = useState(false);
  const [simulateSuccess, setSimulateSuccess] = useState(true);
  const [idempotencyKey] = useState(generateIdempotencyKey());

  if (!booking) {
    navigate(ROUTES.HOME);
    return null;
  }

  const handlePayment = async () => {
    setProcessing(true);
    try {
      await new Promise((resolve) => setTimeout(resolve, 1500));

      const response = await paymentApi.process({
        pnr: booking.pnr,
        amount: booking.totalFare,
        idempotencyKey,
        simulateSuccess,
      });

      showSuccess('Payment successful');
      navigate(
        ROUTES.BOOKING_CONFIRMATION.replace(':pnr', booking.pnr),
        { state: { payment: response.data, booking } }
      );
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setProcessing(false);
    }
  };

  if (processing) {
    return (
      <div className="max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <BookingTimeline currentStep="payment" />
        <div className="max-w-md mx-auto">
          <PaymentProcessing />
        </div>
      </div>
    );
  }

  return (
    <div className="max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <BookingTimeline currentStep="payment" />

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 max-w-5xl mx-auto">
        <div className="lg:col-span-2 space-y-6">
          <div className="glass-card p-6">
            <h2 className="font-display text-xl font-bold text-[var(--color-text-primary)] mb-4">
              Payment Method
            </h2>
            <PaymentMethod selected={method} onChange={setMethod} />
          </div>

          <div className="glass-card p-6">
            <h3 className="font-display font-semibold text-[var(--color-text-primary)] mb-3">
              Simulation (for demo)
            </h3>
            <div className="flex gap-3">
              <button
                type="button"
                onClick={() => setSimulateSuccess(true)}
                className={`flex-1 p-3 rounded-[var(--radius-md)] border text-sm font-medium transition-all ${
                  simulateSuccess
                    ? 'bg-[var(--color-success-bg)] border-[var(--color-success)] text-[var(--color-success)]'
                    : 'bg-[var(--color-bg-secondary)] border-[var(--color-border-light)] text-[var(--color-text-secondary)]'
                }`}
              >
                Simulate Success
              </button>
              <button
                type="button"
                onClick={() => setSimulateSuccess(false)}
                className={`flex-1 p-3 rounded-[var(--radius-md)] border text-sm font-medium transition-all ${
                  !simulateSuccess
                    ? 'bg-[var(--color-error-bg)] border-[var(--color-error)] text-[var(--color-error)]'
                    : 'bg-[var(--color-bg-secondary)] border-[var(--color-border-light)] text-[var(--color-text-secondary)]'
                }`}
              >
                Simulate Failure
              </button>
            </div>
          </div>
        </div>

        <div>
          <div className="glass-card p-6 sticky top-24 space-y-4">
            <h3 className="font-display font-semibold text-[var(--color-text-primary)]">
              Order Summary
            </h3>

            <div className="space-y-2 text-sm">
              <div className="flex justify-between">
                <span className="text-[var(--color-text-secondary)]">PNR</span>
                <span className="font-mono text-[var(--color-accent)]">{booking.pnr}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-[var(--color-text-secondary)]">Train</span>
                <span className="text-[var(--color-text-primary)] text-right">
                  {booking.trainNumber}
                </span>
              </div>
              <div className="flex justify-between">
                <span className="text-[var(--color-text-secondary)]">Journey</span>
                <span className="text-[var(--color-text-primary)]">
                  {formatDate(booking.journeyDate)}
                </span>
              </div>
              <div className="flex justify-between">
                <span className="text-[var(--color-text-secondary)]">Passengers</span>
                <span className="text-[var(--color-text-primary)]">
                  {booking.passengers?.length || 0}
                </span>
              </div>
            </div>

            <div className="divider" />

            <div className="flex justify-between items-center">
              <span className="font-display font-semibold text-[var(--color-text-primary)]">
                Total
              </span>
              <span className="font-display font-bold text-2xl text-[var(--color-accent)]">
                {formatCurrency(booking.totalFare)}
              </span>
            </div>

            <Button fullWidth size="lg" onClick={handlePayment}>
              Pay {formatCurrency(booking.totalFare)}
            </Button>
          </div>
        </div>
      </div>
    </div>
  );
};