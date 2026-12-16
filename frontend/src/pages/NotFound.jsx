import { Link } from 'react-router-dom';
import { Button } from '../components/common/Button';
import { ROUTES } from '../utils/constants';

export const NotFound = () => {
  return (
    <div className="min-h-[calc(100vh-var(--navbar-height))] flex items-center justify-center px-4">
      <div className="text-center">
        <h1 className="font-display text-8xl font-bold gradient-text mb-4">404</h1>
        <h2 className="font-display text-2xl font-bold text-[var(--color-text-primary)] mb-2">
          Page not found
        </h2>
        <p className="text-[var(--color-text-secondary)] mb-8">
          The page you are looking for doesn't exist or has been moved.
        </p>
        <Link to={ROUTES.HOME}>
          <Button size="lg">Back to Home</Button>
        </Link>
      </div>
    </div>
  );
};