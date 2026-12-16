import { Link } from 'react-router-dom';
import { ROUTES } from '../../utils/constants';

export const Footer = () => {
  return (
    <footer className="border-t border-[var(--color-border)] bg-[var(--color-bg-secondary)] mt-auto">
      <div className="max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-10">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-8">
          <div>
            <div className="flex items-center gap-2 mb-3">
              <div className="w-8 h-8 rounded-[var(--radius-md)] bg-[var(--color-accent)] flex items-center justify-center text-[var(--color-text-inverse)] font-display font-bold">
                R
              </div>
              <span className="font-display font-bold text-[var(--color-text-primary)]">
                RailYatra
              </span>
            </div>
            <p className="text-sm text-[var(--color-text-muted)]">
              Book train tickets across India with confidence.
            </p>
          </div>

          <div>
            <h4 className="font-display font-semibold text-sm text-[var(--color-text-primary)] mb-3">
              Quick Links
            </h4>
            <ul className="space-y-2 text-sm text-[var(--color-text-secondary)]">
              <li><Link to={ROUTES.HOME} className="hover:text-[var(--color-accent)] transition-colors">Search Trains</Link></li>
              <li><Link to={ROUTES.PNR_STATUS} className="hover:text-[var(--color-accent)] transition-colors">PNR Status</Link></li>
              <li><Link to={ROUTES.MY_BOOKINGS} className="hover:text-[var(--color-accent)] transition-colors">My Bookings</Link></li>
            </ul>
          </div>

          <div>
            <h4 className="font-display font-semibold text-sm text-[var(--color-text-primary)] mb-3">
              Support
            </h4>
            <ul className="space-y-2 text-sm text-[var(--color-text-secondary)]">
              <li>Help Center</li>
              <li>Contact Us</li>
              <li>FAQs</li>
            </ul>
          </div>

          <div>
            <h4 className="font-display font-semibold text-sm text-[var(--color-text-primary)] mb-3">
              Legal
            </h4>
            <ul className="space-y-2 text-sm text-[var(--color-text-secondary)]">
              <li>Terms of Service</li>
              <li>Privacy Policy</li>
              <li>Refund Policy</li>
            </ul>
          </div>
        </div>

        <div className="mt-8 pt-6 border-t border-[var(--color-border)] flex flex-col sm:flex-row items-center justify-between gap-4">
          <p className="text-xs text-[var(--color-text-muted)]">
            © {new Date().getFullYear()} RailYatra. All rights reserved.
          </p>
          <p className="text-xs text-[var(--color-text-muted)]">
            Built with React, Spring Boot & PostgreSQL
          </p>
        </div>
      </div>
    </footer>
  );
};