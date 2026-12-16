import { forwardRef } from 'react';

export const Select = forwardRef(({
  label,
  options = [],
  placeholder = 'Select an option',
  error,
  required = false,
  className = '',
  ...props
}, ref) => {
  return (
    <div className="w-full">
      {label && (
        <label className="block text-sm font-medium text-[var(--color-text-secondary)] mb-1.5">
          {label}
          {required && <span className="text-[var(--color-error)] ml-0.5">*</span>}
        </label>
      )}
      <select
        ref={ref}
        className={`
          w-full px-4 py-2.5 rounded-[var(--radius-md)]
          bg-[var(--color-bg-secondary)]
          border ${error ? 'border-[var(--color-error)]' : 'border-[var(--color-border-light)]'}
          text-[var(--color-text-primary)]
          transition-all duration-[var(--transition-fast)]
          focus:outline-none focus:border-[var(--color-accent)]
          focus:ring-2 focus:ring-[var(--color-accent)]/20
          cursor-pointer
          ${className}
        `}
        {...props}
      >
        <option value="" disabled>
          {placeholder}
        </option>
        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
      {error && (
        <p className="mt-1.5 text-xs text-[var(--color-error)]">{error}</p>
      )}
    </div>
  );
});

Select.displayName = 'Select';