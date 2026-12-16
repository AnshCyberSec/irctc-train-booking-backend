import { SEAT_CLASSES } from '../../utils/constants';

export const TrainFilters = ({ filters, onFilterChange }) => {
  const handleClassToggle = (classValue) => {
    const current = filters.seatClasses || [];
    const updated = current.includes(classValue)
      ? current.filter((c) => c !== classValue)
      : [...current, classValue];
    onFilterChange({ ...filters, seatClasses: updated });
  };

  const handleTimeChange = (key, value) => {
    onFilterChange({ ...filters, [key]: value });
  };

  return (
    <div className="glass-card p-5">
      <h3 className="font-display font-semibold text-[var(--color-text-primary)] mb-4">
        Filters
      </h3>

      <div className="space-y-5">
        <div>
          <label className="block text-sm font-medium text-[var(--color-text-secondary)] mb-2">
            Seat Class
          </label>
          <div className="flex flex-wrap gap-2">
            {SEAT_CLASSES.map((sc) => (
              <button
                key={sc.value}
                type="button"
                onClick={() => handleClassToggle(sc.value)}
                className={`
                  px-3 py-1.5 rounded-[var(--radius-md)] text-xs font-medium
                  border transition-all
                  ${
                    (filters.seatClasses || []).includes(sc.value)
                      ? 'bg-[var(--color-accent)]/10 border-[var(--color-accent)] text-[var(--color-accent)]'
                      : 'bg-[var(--color-bg-secondary)] border-[var(--color-border-light)] text-[var(--color-text-secondary)] hover:border-[var(--color-border)]'
                  }
                `}
              >
                {sc.label}
              </button>
            ))}
          </div>
        </div>

        <div>
          <label className="block text-sm font-medium text-[var(--color-text-secondary)] mb-2">
            Departure Time
          </label>
          <div className="grid grid-cols-2 gap-2">
            <select
              value={filters.departureFrom || ''}
              onChange={(e) => handleTimeChange('departureFrom', e.target.value)}
              className="px-3 py-2 rounded-[var(--radius-md)] bg-[var(--color-bg-secondary)] border border-[var(--color-border-light)] text-sm text-[var(--color-text-primary)] focus:outline-none focus:border-[var(--color-accent)]"
            >
              <option value="">From</option>
              <option value="00:00">00:00</option>
              <option value="06:00">06:00</option>
              <option value="12:00">12:00</option>
              <option value="18:00">18:00</option>
            </select>
            <select
              value={filters.departureTo || ''}
              onChange={(e) => handleTimeChange('departureTo', e.target.value)}
              className="px-3 py-2 rounded-[var(--radius-md)] bg-[var(--color-bg-secondary)] border border-[var(--color-border-light)] text-sm text-[var(--color-text-primary)] focus:outline-none focus:border-[var(--color-accent)]"
            >
              <option value="">To</option>
              <option value="06:00">06:00</option>
              <option value="12:00">12:00</option>
              <option value="18:00">18:00</option>
              <option value="23:59">23:59</option>
            </select>
          </div>
        </div>
      </div>
    </div>
  );
};