import { SEAT_CLASSES } from '../../utils/constants';

export const SeatClassSelector = ({ selected, onChange, availability = [] }) => {
  const getAvailability = (classValue) => {
    const found = availability.find((a) => a.seatClass === classValue);
    return found?.availableSeats ?? null;
  };

  return (
    <div className="space-y-2">
      <label className="block text-sm font-medium text-[var(--color-text-secondary)]">
        Select Seat Class *
      </label>
      <div className="grid grid-cols-2 md:grid-cols-3 gap-2">
        {SEAT_CLASSES.map((sc) => {
          const avail = getAvailability(sc.value);
          const isAvailable = avail === null || avail > 0;

          return (
            <button
              key={sc.value}
              type="button"
              onClick={() => isAvailable && onChange(sc.value)}
              disabled={!isAvailable}
              className={`
                p-3 rounded-[var(--radius-md)] border text-left transition-all
                ${
                  selected === sc.value
                    ? 'bg-[var(--color-accent)]/10 border-[var(--color-accent)] text-[var(--color-accent)]'
                    : isAvailable
                    ? 'bg-[var(--color-bg-secondary)] border-[var(--color-border-light)] text-[var(--color-text-primary)] hover:border-[var(--color-accent)]/50'
                    : 'bg-[var(--color-bg-secondary)] border-[var(--color-border)] text-[var(--color-text-muted)] opacity-50 cursor-not-allowed'
                }
              `}
            >
              <div className="flex items-center justify-between mb-1">
                <span className="text-xs font-medium">{sc.label}</span>
              </div>
              {avail !== null && (
                <p className={`text-xs ${isAvailable ? 'text-[var(--color-success)]' : 'text-[var(--color-error)]'}`}>
                  {isAvailable ? `${avail} available` : 'No seats'}
                </p>
              )}
            </button>
          );
        })}
      </div>
    </div>
  );
};