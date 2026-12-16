import { formatCurrency, formatDate, formatTime } from '../../utils/formatters';

export const BookingSummary = ({ train, source, destination, journeyDate, seatClass, passengers }) => {
  const totalFare = 500 * passengers.length;

  return (
    <div className="glass-card p-5">
      <h3 className="font-display font-semibold text-lg text-[var(--color-text-primary)] mb-4">
        Booking Summary
      </h3>

      <div className="space-y-3 text-sm">
        <div className="flex justify-between">
          <span className="text-[var(--color-text-secondary)]">Train</span>
          <span className="text-[var(--color-text-primary)] font-medium">
            {train.trainNumber} · {train.trainName}
          </span>
        </div>
        <div className="flex justify-between">
          <span className="text-[var(--color-text-secondary)]">Route</span>
          <span className="text-[var(--color-text-primary)] font-medium">
            {source} → {destination}
          </span>
        </div>
        <div className="flex justify-between">
          <span className="text-[var(--color-text-secondary)]">Journey Date</span>
          <span className="text-[var(--color-text-primary)] font-medium">
            {formatDate(journeyDate)}
          </span>
        </div>
        <div className="flex justify-between">
          <span className="text-[var(--color-text-secondary)]">Class</span>
          <span className="text-[var(--color-text-primary)] font-medium">
            {seatClass}
          </span>
        </div>
        <div className="flex justify-between">
          <span className="text-[var(--color-text-secondary)]">Passengers</span>
          <span className="text-[var(--color-text-primary)] font-medium">
            {passengers.length}
          </span>
        </div>

        <div className="divider my-3" />

        <div className="flex justify-between items-center">
          <span className="font-display font-semibold text-[var(--color-text-primary)]">
            Total Fare
          </span>
          <span className="font-display font-bold text-xl text-[var(--color-accent)]">
            {formatCurrency(totalFare)}
          </span>
        </div>
      </div>
    </div>
  );
};