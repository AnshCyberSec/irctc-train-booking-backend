const methods = [
  { id: 'card', label: 'Credit / Debit Card', description: 'Visa, Mastercard, RuPay' },
  { id: 'upi', label: 'UPI', description: 'Google Pay, PhonePe, Paytm' },
  { id: 'netbanking', label: 'Net Banking', description: 'All major banks' },
];

export const PaymentMethod = ({ selected, onChange }) => {
  return (
    <div className="space-y-3">
      <label className="block text-sm font-medium text-[var(--color-text-secondary)]">
        Payment Method
      </label>
      <div className="space-y-2">
        {methods.map((method) => (
          <button
            key={method.id}
            type="button"
            onClick={() => onChange(method.id)}
            className={`
              w-full p-4 rounded-[var(--radius-md)] border text-left transition-all
              ${
                selected === method.id
                  ? 'bg-[var(--color-accent)]/10 border-[var(--color-accent)]'
                  : 'bg-[var(--color-bg-secondary)] border-[var(--color-border-light)] hover:border-[var(--color-accent)]/50'
              }
            `}
          >
            <div className="flex items-center justify-between">
              <div>
                <p className="font-medium text-sm text-[var(--color-text-primary)]">
                  {method.label}
                </p>
                <p className="text-xs text-[var(--color-text-muted)] mt-0.5">
                  {method.description}
                </p>
              </div>
              <div
                className={`
                  w-5 h-5 rounded-full border-2 flex items-center justify-center
                  ${
                    selected === method.id
                      ? 'border-[var(--color-accent)] bg-[var(--color-accent)]'
                      : 'border-[var(--color-border-light)]'
                  }
                `}
              >
                {selected === method.id && (
                  <span className="w-2 h-2 rounded-full bg-[var(--color-text-inverse)]" />
                )}
              </div>
            </div>
          </button>
        ))}
      </div>
    </div>
  );
};