const variantClasses = {
  primary: 'bg-[var(--color-accent)] hover:bg-[var(--color-accent-hover)] text-[var(--color-text-inverse)] shadow-[var(--shadow-accent)]',
  secondary: 'bg-[var(--color-bg-elevated)] hover:bg-[var(--color-bg-tertiary)] text-[var(--color-text-primary)] border border-[var(--color-border-light)]',
  outline: 'bg-transparent hover:bg-[var(--color-bg-elevated)] text-[var(--color-accent)] border border-[var(--color-accent)]',
  ghost: 'bg-transparent hover:bg-[var(--color-bg-elevated)] text-[var(--color-text-secondary)]',
  danger: 'bg-[var(--color-error)] hover:bg-red-600 text-white',
  success: 'bg-[var(--color-success)] hover:bg-emerald-600 text-white',
};

const sizeClasses = {
  sm: 'px-3 py-1.5 text-sm',
  md: 'px-5 py-2.5 text-sm',
  lg: 'px-7 py-3 text-base',
};

export const Button = ({
  children,
  variant = 'primary',
  size = 'md',
  loading = false,
  disabled = false,
  fullWidth = false,
  icon = null,
  type = 'button',
  onClick,
  className = '',
  ...props
}) => {
  const isDisabled = disabled || loading;

  return (
    <button
      type={type}
      onClick={onClick}
      disabled={isDisabled}
      className={`
        inline-flex items-center justify-center gap-2
        font-medium rounded-[var(--radius-md)]
        transition-all duration-[var(--transition-fast)]
        focus-ring cursor-pointer
        disabled:opacity-50 disabled:cursor-not-allowed
        ${variantClasses[variant]}
        ${sizeClasses[size]}
        ${fullWidth ? 'w-full' : ''}
        ${className}
      `}
      {...props}
    >
      {loading ? (
        <span className="inline-block w-4 h-4 border-2 border-current border-t-transparent rounded-full animate-spin" />
      ) : (
        icon && <span className="flex items-center">{icon}</span>
      )}
      {children}
    </button>
  );
};