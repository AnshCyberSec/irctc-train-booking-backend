import { formatTime, formatDayOffset } from '../../utils/formatters';

export const TrainRouteTimeline = ({ stops = [] }) => {
  if (!stops || stops.length === 0) {
    return (
      <p className="text-sm text-[var(--color-text-muted)]">
        Route details not available.
      </p>
    );
  }

  return (
    <div className="relative">
      <div className="absolute left-3 top-2 bottom-2 w-0.5 bg-[var(--color-border-light)]" />

      <div className="space-y-6">
        {stops.map((stop, index) => (
          <div key={stop.sequenceNumber || index} className="relative flex items-start gap-4 pl-0">
            <div
              className={`
                relative z-10 w-6 h-6 rounded-full flex items-center justify-center
                text-xs font-bold shrink-0
                ${
                  index === 0 || index === stops.length - 1
                    ? 'bg-[var(--color-accent)] text-[var(--color-text-inverse)]'
                    : 'bg-[var(--color-bg-elevated)] border-2 border-[var(--color-border-light)] text-[var(--color-text-secondary)]'
                }
              `}
            >
              {stop.sequenceNumber}
            </div>

            <div className="flex-1 pt-0.5">
              <div className="flex items-center gap-2">
                <span className="font-mono font-semibold text-[var(--color-accent)]">
                  {stop.stationCode}
                </span>
                <span className="text-sm text-[var(--color-text-secondary)]">
                  {stop.stationName}
                </span>
              </div>
              <div className="flex gap-4 mt-1 text-xs text-[var(--color-text-muted)]">
                {stop.arrivalTime && (
                  <span>Arr: {formatTime(stop.arrivalTime)}</span>
                )}
                {stop.departureTime && (
                  <span>Dep: {formatTime(stop.departureTime)}</span>
                )}
                {stop.dayOffset > 0 && (
                  <span className="text-[var(--color-accent)]">
                    {formatDayOffset(stop.dayOffset)}
                  </span>
                )}
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};