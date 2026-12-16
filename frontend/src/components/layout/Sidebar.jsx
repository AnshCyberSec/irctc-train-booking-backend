import { NavLink } from 'react-router-dom';
import { ROUTES } from '../../utils/constants';

const navItems = [
  { label: 'Dashboard', path: ROUTES.ADMIN_DASHBOARD, end: true },
  { label: 'Trains', path: ROUTES.ADMIN_TRAINS },
];

export const Sidebar = () => {
  return (
    <aside className="hidden lg:flex lg:flex-col w-[var(--sidebar-width)] min-h-[calc(100vh-var(--navbar-height))] bg-[var(--color-bg-secondary)] border-r border-[var(--color-border)] p-6">
      <p className="text-xs font-medium uppercase tracking-wider text-[var(--color-text-muted)] mb-4">
        Admin Panel
      </p>
      <nav className="flex flex-col gap-1">
        {navItems.map((item) => (
          <NavLink
            key={item.path}
            to={item.path}
            end={item.end}
            className={({ isActive }) =>
              `px-4 py-2.5 rounded-[var(--radius-md)] text-sm font-medium transition-colors ${
                isActive
                  ? 'bg-[var(--color-accent)]/10 text-[var(--color-accent)] border border-[var(--color-accent)]/30'
                  : 'text-[var(--color-text-secondary)] hover:bg-[var(--color-bg-elevated)] hover:text-[var(--color-text-primary)]'
              }`
            }
          >
            {item.label}
          </NavLink>
        ))}
      </nav>
    </aside>
  );
};