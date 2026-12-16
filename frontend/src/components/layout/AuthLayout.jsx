import { Link } from 'react-router-dom';
import { ROUTES } from '../../utils/constants';

export const AuthLayout = ({ children, title, subtitle }) => {
  return (
    <div className="min-h-screen flex">
      <div className="hidden lg:flex lg:w-1/2 bg-[var(--color-bg-secondary)] border-r border-[var(--color-border)] relative overflow-hidden">
        <div className="absolute inset-0 opacity-5">
          <div className="absolute top-1/4 left-1/4 w-96 h-96 rounded-full bg-[var(--color-accent)] blur-3xl" />
          <div className="absolute bottom-1/4 right-1/4 w-80 h-80 rounded-full bg-[var(--color-info)] blur-3xl" />
        </div>
        <div className="relative z-10 flex flex-col justify-between p-12">
          <Link to={ROUTES.HOME} className="flex items-center gap-2">
            <div className="w-10 h-10 rounded-[var(--radius-md)] bg-[var(--color-accent)] flex items-center justify-center text-[var(--color-text-inverse)] font-display font-bold text-xl">
              R
            </div>
            <span className="font-display font-bold text-xl text-[var(--color-text-primary)]">
              RailYatra
            </span>
          </Link>

          <div>
            <h1 className="font-display text-4xl font-bold text-[var(--color-text-primary)] leading-tight mb-4">
              Journey smarter with{' '}
              <span className="gradient-text">India's fastest</span>{' '}
              train booking
            </h1>
            <p className="text-[var(--color-text-secondary)] text-lg leading-relaxed">
              Book tickets across 10+ stations, check live PNR status, and manage all your journeys in one place.
            </p>
          </div>

          <div className="flex items-center gap-6 text-sm text-[var(--color-text-muted)]">
            <span>Secure payments</span>
            <span className="w-1 h-1 rounded-full bg-[var(--color-text-muted)]" />
            <span>Instant confirmation</span>
            <span className="w-1 h-1 rounded-full bg-[var(--color-text-muted)]" />
            <span>24x7 support</span>
          </div>
        </div>
      </div>

      <div className="w-full lg:w-1/2 flex items-center justify-center p-6 sm:p-12">
        <div className="w-full max-w-md">
          <div className="lg:hidden mb-8">
            <Link to={ROUTES.HOME} className="flex items-center gap-2">
              <div className="w-10 h-10 rounded-[var(--radius-md)] bg-[var(--color-accent)] flex items-center justify-center text-[var(--color-text-inverse)] font-display font-bold text-xl">
                R
              </div>
              <span className="font-display font-bold text-xl text-[var(--color-text-primary)]">
                RailYatra
              </span>
            </Link>
          </div>

          <div className="mb-8">
            <h2 className="font-display text-3xl font-bold text-[var(--color-text-primary)] mb-2">
              {title}
            </h2>
            {subtitle && (
              <p className="text-[var(--color-text-secondary)]">{subtitle}</p>
            )}
          </div>

          {children}
        </div>
      </div>
    </div>
  );
};