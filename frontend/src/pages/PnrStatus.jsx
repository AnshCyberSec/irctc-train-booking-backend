import { useState } from 'react';
import { pnrApi } from '../api/pnr.api';
import { Input } from '../components/common/Input';
import { Button } from '../components/common/Button';
import { Badge } from '../components/common/Badge';
import { Loader } from '../components/common/Loader';
import { EmptyState } from '../components/common/EmptyState';
import { useToast } from '../hooks/useToast';
import { extractErrorMessage } from '../utils/errorHandler';
import { formatDate, formatCurrency, formatTime } from '../utils/formatters';
import { BOOKING_STATUS_CONFIG } from '../utils/constants';

export const PnrStatus = () => {
  const { showError } = useToast();

  const [pnr, setPnr] = useState('');
  const [booking, setBooking] = useState(null);
  const [loading, setLoading] = useState(false);
  const [searched, setSearched] = useState(false);

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!pnr.trim()) {
      showError('Please enter a PNR number');
      return;
    }
    setLoading(true);
    setSearched(true);
    try {
      const response = await pnrApi.getStatus(pnr.trim());
      setBooking(response.data);
    } catch (err) {
      showError(extractErrorMessage(err));
      setBooking(null);
    } finally {
      setLoading(false);
    }
  };

  const statusConfig = booking
    ? BOOKING_STATUS_CONFIG[booking.status] || { label: booking.status, color: 'neutral' }
    : null;

  return (
    <div className="max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="max-w-2xl mx-auto">
        <div className="text-center mb-8">
          <h1 className="font-display text-3xl font-bold text-[var(--color-text-primary)] mb-2">
            PNR Status
          </h1>
          <p className="text-[var(--color-text-secondary)]">
            Enter your PNR number to check booking status
          </p>
        </div>

        <form onSubmit={handleSearch} className="glass-card p-6 mb-6">
          <div className="flex flex-col sm:flex-row gap-3">
            <div className="flex-1">
              <Input
                value={pnr}
                onChange={(e) => setPnr(e.target.value)}
                placeholder="Enter 10-digit PNR"
                maxLength={10}
              />
            </div>
            <Button type="submit" loading={loading} size="lg">
              Check Status
            </Button>
          </div>
        </form>

        {loading && <Loader text="Fetching PNR status..." />}

        {!loading && searched && !booking && (
          <EmptyState
            title="Booking not found"
            description="Please check your PNR number and try again."
          />
        )}

        {!loading && booking && (
          <div className="glass-card p-6 animate-fade-in-up">
            <div className="flex items-center justify-between mb-6">
              <div>
                <p className="text-xs text-[var(--color-text-muted)] uppercase tracking-wider">
                  PNR
                </p>
                <p className="font-mono font-bold text-2xl text-[var(--color-accent)]">
                  {booking.pnr}
                </p>
              </div>
              <Badge color={statusConfig.color} size="lg" dot>
                {statusConfig.label}
              </Badge>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 mb-6">
              <div>
                <p className="text-xs text-[var(--color-text-muted)] mb-1">Train</p>
                <p className="font-medium text-[var(--color-text-primary)]">
                  {booking.trainNumber} · {booking.trainName}
                </p>
              </div>
              <div>
                <p className="text-xs text-[var(--color-text-muted)] mb-1">Journey Date</p>
                <p className="font-medium text-[var(--color-text-primary)]">
                  {formatDate(booking.journeyDate)}
                </p>
              </div>
              <div>
                <p className="text-xs text-[var(--color-text-muted)] mb-1">Route</p>
                <p className="font-medium text-[var(--color-text-primary)]">
                  {booking.sourceCode} → {booking.destinationCode}
                </p>
              </div>
              <div>
                <p className="text-xs text-[var(--color-text-muted)] mb-1">Total Fare</p>
                <p className="font-medium text-[var(--color-accent)]">
                  {formatCurrency(booking.totalFare)}
                </p>
              </div>
            </div>

            <div className="divider mb-6" />

            <h3 className="font-display font-semibold text-[var(--color-text-primary)] mb-4">
              Passengers
            </h3>
            <div className="space-y-3">
              {(booking.passengers || []).map((p, index) => (
                <div
                  key={index}
                  className="flex items-center justify-between p-3 rounded-[var(--radius-md)] bg-[var(--color-bg-secondary)]"
                >
                  <div>
                    <p className="font-medium text-[var(--color-text-primary)]">
                      {p.name}
                    </p>
                    <p className="text-xs text-[var(--color-text-muted)]">
                      {p.age} yrs · {p.gender}
                    </p>
                  </div>
                  <div className="text-right">
                    <p className="font-mono text-sm font-semibold text-[var(--color-accent)]">
                      {p.coach}-{p.seatNumber}
                    </p>
                    <p className="text-xs text-[var(--color-text-muted)]">Seat</p>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};