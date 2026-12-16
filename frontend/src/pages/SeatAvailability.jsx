import { useEffect, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { seatApi } from '../api/seat.api';
import { SeatClassSelector } from '../components/booking/SeatClassSelector';
import { TrainRouteTimeline } from '../components/train/TrainRouteTimeline';
import { BookingTimeline } from '../components/booking/BookingTimeline';
import { Button } from '../components/common/Button';
import { Loader } from '../components/common/Loader';
import { Badge } from '../components/common/Badge';
import { useToast } from '../hooks/useToast';
import { extractErrorMessage } from '../utils/errorHandler';
import { formatDate, formatTime, formatDuration } from '../utils/formatters';
import { ROUTES } from '../utils/constants';

export const SeatAvailability = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const { showError } = useToast();

  const { train, source, destination, journeyDate } = location.state || {};

  const [availability, setAvailability] = useState([]);
  const [selectedClass, setSelectedClass] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!train || !source || !destination || !journeyDate) {
      navigate(ROUTES.HOME);
      return;
    }
    fetchAvailability();
  }, []);

  const fetchAvailability = async () => {
    setLoading(true);
    try {
      const response = await seatApi.getAllClassesAvailability({
        trainId: train.trainId,
        source,
        destination,
        journeyDate,
      });
      const classes = response.data || [];
      setAvailability(classes);
      const available = classes.find((c) => c.availableSeats > 0);
      if (available) setSelectedClass(available.seatClass);
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  const handleProceed = () => {
    if (!selectedClass) {
      showError('Please select a seat class');
      return;
    }
    navigate(ROUTES.BOOKING.replace(':trainId', train.trainId), {
      state: { train, source, destination, journeyDate, seatClass: selectedClass },
    });
  };

  if (loading) return <Loader text="Checking seat availability..." />;

  return (
    <div className="max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <BookingTimeline currentStep="select" />

      <div className="glass-card p-6 mb-6">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div>
            <div className="flex items-center gap-3 mb-2">
              <span className="font-mono text-sm font-semibold text-[var(--color-accent)]">
                {train.trainNumber}
              </span>
              <h1 className="font-display text-xl font-bold text-[var(--color-text-primary)]">
                {train.trainName}
              </h1>
            </div>
            <div className="flex flex-wrap gap-4 text-sm text-[var(--color-text-secondary)]">
              <span>
                {formatTime(train.departureTime)} ({source})
              </span>
              <span>→</span>
              <span>
                {formatTime(train.arrivalTime)} ({destination})
              </span>
              <span>· {formatDate(journeyDate)}</span>
              <span>· {formatDuration(train.durationMinutes)}</span>
            </div>
          </div>
          <Badge color="accent" size="lg">
            {train.dayOffset > 0 ? `+${train.dayOffset} day` : 'Same day'}
          </Badge>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-6">
          <div className="glass-card p-6">
            <SeatClassSelector
              selected={selectedClass}
              onChange={setSelectedClass}
              availability={availability}
            />
          </div>

          <div className="glass-card p-6">
            <h3 className="font-display font-semibold text-lg text-[var(--color-text-primary)] mb-4">
              Route
            </h3>
            <TrainRouteTimeline stops={train.stops || []} />
          </div>
        </div>

        <div>
          <div className="glass-card p-6 sticky top-24">
            <h3 className="font-display font-semibold text-[var(--color-text-primary)] mb-4">
              Availability
            </h3>
            <div className="space-y-3 mb-6">
              {availability.map((a) => (
                <div key={a.seatClass} className="flex justify-between text-sm">
                  <span className="text-[var(--color-text-secondary)]">
                    {a.seatClass}
                  </span>
                  <span
                    className={
                      a.availableSeats > 0
                        ? 'text-[var(--color-success)] font-medium'
                        : 'text-[var(--color-error)] font-medium'
                    }
                  >
                    {a.availableSeats} / {a.totalSeats}
                  </span>
                </div>
              ))}
            </div>

            <Button fullWidth size="lg" onClick={handleProceed} disabled={!selectedClass}>
              Proceed to Book
            </Button>
          </div>
        </div>
      </div>
    </div>
  );
};