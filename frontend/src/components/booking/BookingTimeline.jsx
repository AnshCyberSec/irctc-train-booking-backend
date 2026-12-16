const steps = [
  { key: 'search', label: 'Search Train' },
  { key: 'select', label: 'Select Train' },
  { key: 'passengers', label: 'Passenger Details' },
  { key: 'payment', label: 'Payment' },
  { key: 'confirmation', label: 'Confirmation' },
];

export const BookingTimeline = ({ currentStep }) => {
  const currentIndex = steps.findIndex((s) => s.key === currentStep);

  return (
    <div className="flex items-center justify-between max-w-3xl mx-auto mb-8">
      {steps.map((step, index) => {
        const isCompleted = index < currentIndex;
        const isCurrent = index === currentIndex;

        return (
          <div key={step.key} className="flex items-center flex-1 last:flex-none">
            <div className="flex flex-col items-center">
              <div
                className={`
                  w-8 h-8 rounded-full flex items-center justify-center text-xs font-bold
                  transition-all
                  ${
                    isCompleted
                      ? 'bg-[var(--color-success)] text-white'
                      : isCurrent
                      ? 'bg-[var(--color-accent)] text-[var(--color-text-inverse)] shadow-[var(--shadow-accent)]'
                      : 'bg-[var(--color-bg-elevated)] text-[var(--color-text-muted)] border border-[var(--color-border-light)]'
                  }
                `}
              >
                {isCompleted ? '✓' : index + 1}
              </div>
              <span
                className={`mt-1.5 text-xs font-medium hidden sm:block ${
                  isCurrent
                    ? 'text-[var(--color-accent)]'
                    : isCompleted
                    ? 'text-[var(--color-success)]'
                    : 'text-[var(--color-text-muted)]'
                }`}
              >
                {step.label}
              </span>
            </div>
            {index < steps.length - 1 && (
              <div
                className={`
                  flex-1 h-0.5 mx-2
                  ${index < currentIndex ? 'bg-[var(--color-success)]' : 'bg-[var(--color-border-light)]'}
                `}
              />
            )}
          </div>
        );
      })}
    </div>
  );
};