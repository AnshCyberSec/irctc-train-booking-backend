import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { StationAutocomplete } from '../components/train/StationAutocomplete';
import { Button } from '../components/common/Button';
import { useToast } from '../hooks/useToast';
import { ROUTES } from '../utils/constants';

export const Home = () => {
  const navigate = useNavigate();
  const { showError } = useToast();
  const [source, setSource] = useState('');
  const [destination, setDestination] = useState('');
  const [journeyDate, setJourneyDate] = useState('');

  const handleSearch = (e) => {
    e.preventDefault();
    if (!source || !destination || !journeyDate) {
      showError('Please fill all search fields');
      return;
    }
    if (source === destination) {
      showError('Source and destination cannot be the same');
      return;
    }
    navigate(ROUTES.TRAIN_SEARCH, {
      state: { source, destination, journeyDate },
    });
  };

  const today = new Date().toISOString().split('T')[0];

  return (
    <div className="min-h-[calc(100vh-var(--navbar-height))]">
      <section className="relative overflow-hidden border-b border-[var(--color-border)]">
        <div className="absolute inset-0 opacity-10 pointer-events-none">
          <div className="absolute top-20 left-10 w-96 h-96 rounded-full bg-[var(--color-accent)] blur-3xl" />
          <div className="absolute bottom-10 right-10 w-80 h-80 rounded-full bg-[var(--color-info)] blur-3xl" />
        </div>

        <div className="relative max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-20">
          <div className="text-center mb-12 animate-fade-in-up">
            <h1 className="font-display text-4xl sm:text-5xl lg:text-6xl font-bold text-[var(--color-text-primary)] leading-tight mb-4">
              Book your next{' '}
              <span className="gradient-text">train journey</span>
            </h1>
            <p className="text-lg text-[var(--color-text-secondary)] max-w-2xl mx-auto">
              Search trains across India, check live availability, and book tickets in seconds.
            </p>
          </div>

          <div className="glass-card p-6 max-w-4xl mx-auto animate-fade-in-up">
            <form onSubmit={handleSearch} className="grid grid-cols-1 md:grid-cols-4 gap-4 items-end">
              <StationAutocomplete
                label="From"
                value={source}
                onChange={setSource}
                placeholder="Source station"
                required
              />
              <StationAutocomplete
                label="To"
                value={destination}
                onChange={setDestination}
                placeholder="Destination station"
                required
              />
              <div>
                <label className="block text-sm font-medium text-[var(--color-text-secondary)] mb-1.5">
                  Journey Date <span className="text-[var(--color-error)]">*</span>
                </label>
                <input
                  type="date"
                  value={journeyDate}
                  min={today}
                  onChange={(e) => setJourneyDate(e.target.value)}
                  className="w-full px-4 py-2.5 rounded-[var(--radius-md)] bg-[var(--color-bg-secondary)] border border-[var(--color-border-light)] text-[var(--color-text-primary)] focus:outline-none focus:border-[var(--color-accent)] focus:ring-2 focus:ring-[var(--color-accent)]/20"
                />
              </div>
              <Button type="submit" size="lg" fullWidth>
                Search Trains
              </Button>
            </form>
          </div>
        </div>
      </section>

      <section className="max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-16">
        <h2 className="font-display text-2xl font-bold text-[var(--color-text-primary)] text-center mb-10">
          Why choose RailYatra
        </h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {[
            { title: 'Live Seat Availability', desc: 'Real-time segment-based seat allocation for accurate bookings.' },
            { title: 'Instant Confirmation', desc: 'Book tickets and get your PNR instantly with secure payments.' },
            { title: 'Manage Easily', desc: 'View bookings, check PNR status, and cancel anytime.' },
          ].map((item, i) => (
            <div key={i} className="glass-card p-6 glass-card-hover transition-all">
              <h3 className="font-display font-semibold text-lg text-[var(--color-text-primary)] mb-2">
                {item.title}
              </h3>
              <p className="text-sm text-[var(--color-text-secondary)]">{item.desc}</p>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
};