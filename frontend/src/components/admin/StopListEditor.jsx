import { StationAutocomplete } from '../train/StationAutocomplete';
import { Button } from '../common/Button';

export const StopListEditor = ({ stops, onChange }) => {
  const addStop = () => {
    const nextSeq = stops.length + 1;
    onChange([
      ...stops,
      {
        stationCode: '',
        sequenceNumber: nextSeq,
        arrivalTime: '',
        departureTime: '',
        dayOffset: 0,
      },
    ]);
  };

  const removeStop = (index) => {
    const updated = stops.filter((_, i) => i !== index).map((s, i) => ({
      ...s,
      sequenceNumber: i + 1,
    }));
    onChange(updated);
  };

  const updateStop = (index, field, value) => {
    const updated = stops.map((s, i) =>
      i === index ? { ...s, [field]: value } : s
    );
    onChange(updated);
  };

  return (
    <div className="space-y-3">
      <div className="flex items-center justify-between">
        <label className="block text-sm font-medium text-[var(--color-text-secondary)]">
          Route Stops *
        </label>
        <Button variant="secondary" size="sm" onClick={addStop}>
          + Add Stop
        </Button>
      </div>

      {stops.map((stop, index) => (
        <div key={index} className="glass-card p-4">
          <div className="flex items-center justify-between mb-3">
            <span className="text-xs font-semibold text-[var(--color-accent)]">
              Stop {index + 1} (Sequence {stop.sequenceNumber})
            </span>
            {stops.length > 1 && (
              <button
                type="button"
                onClick={() => removeStop(index)}
                className="text-xs text-[var(--color-error)] hover:underline"
              >
                Remove
              </button>
            )}
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            <StationAutocomplete
              label="Station"
              value={stop.stationCode}
              onChange={(code) => updateStop(index, 'stationCode', code)}
              required
            />

            <div>
              <label className="block text-xs font-medium text-[var(--color-text-secondary)] mb-1.5">
                Day Offset
              </label>
              <input
                type="number"
                value={stop.dayOffset || 0}
                onChange={(e) => updateStop(index, 'dayOffset', parseInt(e.target.value) || 0)}
                min="0"
                className="w-full px-3 py-2 rounded-[var(--radius-md)] bg-[var(--color-bg-secondary)] border border-[var(--color-border-light)] text-sm text-[var(--color-text-primary)] focus:outline-none focus:border-[var(--color-accent)]"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-[var(--color-text-secondary)] mb-1.5">
                Arrival Time
              </label>
              <input
                type="time"
                value={stop.arrivalTime || ''}
                onChange={(e) => updateStop(index, 'arrivalTime', e.target.value)}
                className="w-full px-3 py-2 rounded-[var(--radius-md)] bg-[var(--color-bg-secondary)] border border-[var(--color-border-light)] text-sm text-[var(--color-text-primary)] focus:outline-none focus:border-[var(--color-accent)]"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-[var(--color-text-secondary)] mb-1.5">
                Departure Time
              </label>
              <input
                type="time"
                value={stop.departureTime || ''}
                onChange={(e) => updateStop(index, 'departureTime', e.target.value)}
                className="w-full px-3 py-2 rounded-[var(--radius-md)] bg-[var(--color-bg-secondary)] border border-[var(--color-border-light)] text-sm text-[var(--color-text-primary)] focus:outline-none focus:border-[var(--color-accent)]"
              />
            </div>
          </div>
        </div>
      ))}
    </div>
  );
};