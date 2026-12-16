import { formatTime, formatDuration, formatDayOffset } from '../../utils/formatters';
import { Button } from '../common/Button';

export const TrainCard = ({ train, onSelect }) => {
  return (
    <div className="glass-card glass-card-hover p-5 transition-all">
      <div className="flex flex-col md:flex-row md:items-center gap-4">
        <div className="flex-1">
          <div className="flex items-center gap-3 mb-3">
            <span className="font-mono text-sm font-semibold text-[var(--color-accent)]">
              {train.trainNumber}
            </span>
            <h3 className="font-display text-lg font-semibold text-[var(--color-text-primary)]">
              {train.trainName}
            </h3>
          </div>

          <div className="flex items-center gap-4 text-sm">
            <div>
              <p className="font-display font-bold text-xl text-[var(--color-text-primary)]">
                {formatTime(train.departureTime)}
              </p>
              <p className="text-[var(--color-text-muted)] text-xs mt-0.5">
                {train.sourceCode} · {train.sourceName}
              </p>
            </div>

            <div className="flex-1 flex items-center gap-2">
              <div className="flex-1 h-px bg-[var(--color-border-light)] relative">
                <div className="absolute inset-0 flex items-center justify-center">
                  <span className="bg-[var(--color-bg-primary)] px-2 text-xs text-[var(--color-text-muted)]">
                    {formatDuration(train.durationMinutes)}
                  </span>
                </div>
              </div>
            </div>

            <div className="text-right">
              <p className="font-display font-bold text-xl text-[var(--color-text-primary)]">
                {formatTime(train.arrivalTime)}
                {train.dayOffset > 0 && (
                  <span className="text-xs text-[var(--color-accent)] ml-1">
                    {formatDayOffset(train.dayOffset)}
                  </span>
                )}
              </p>
              <p className="text-[var(--color-text-muted)] text-xs mt-0.5">
                {train.destinationCode} · {train.destinationName}
              </p>
            </div>
          </div>
        </div>

        <div className="flex flex-col items-end gap-2">
          <Button onClick={() => onSelect(train)}>
            Check Availability
          </Button>
        </div>
      </div>
    </div>
  );
};