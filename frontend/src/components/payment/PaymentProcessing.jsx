export const PaymentProcessing = () => {
  return (
    <div className="glass-card p-8 text-center">
      <div className="w-16 h-16 mx-auto mb-6 rounded-full border-4 border-[var(--color-accent)] border-t-transparent animate-spin" />
      <h3 className="font-display text-xl font-semibold text-[var(--color-text-primary)] mb-2">
        Processing Payment
      </h3>
      <p className="text-sm text-[var(--color-text-secondary)]">
        Please do not close this window. This may take a few moments.
      </p>
    </div>
  );
};