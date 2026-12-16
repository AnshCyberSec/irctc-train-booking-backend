export const AdminStatsCard = ({ label, value, icon, color = 'accent' }) => {
  const colorClasses = {
    accent: 'text-[var(--color-accent)] bg-[var(--color-accent)]/10',
    success: 'text-[var(--color-success)] bg-[var(--color-success-bg)]',
    info: 'text-[var(--color-info)] bg-[var(--color-info-bg)]',
    warning: 'text-[var(--color-warning)] bg-[var(--color-warning-bg)]',
  };

  return (
    <div className="glass-card p-5">
      <div className="flex items-center justify-between">
        <div>
          <p className="text-xs font-medium text-[var(--color-text-muted)] uppercase tracking-wider">
            {label}
          </p>
          <p className="font-display text-3xl font-bold text-[var(--color-text-primary)] mt-1">
            {value}
          </p>
        </div>
        {icon && (
          <div className={`w-12 h-12 rounded-[var(--radius-md)] flex items-center justify-center ${colorClasses[color]}`}>
            {icon}
          </div>
        )}
      </div>
    </div>
  );
};