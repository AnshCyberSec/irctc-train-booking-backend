import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { bookingApi } from '../api/booking.api';
import { PassengerForm } from '../components/booking/PassengerForm';
import { BookingSummary } from '../components/booking/BookingSummary';
import { BookingTimeline } from '../components/booking/BookingTimeline';
import { Button } from '../components/common/Button';
import { useToast } from '../hooks/useToast';
import { extractErrorMessage } from '../utils/errorHandler';
import { generateIdempotencyKey } from '../utils/validators';
import { MAX_PASSENGERS, ROUTES } from '../utils/constants';

export const BookingPage = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const { showSuccess, showError } = useToast();

  const { train, source, destination, journeyDate, seatClass } = location.state || {};

  const [passengers, setPassengers] = useState([
    { name: '', age: '', gender: '' },
  ]);
  const [loading, setLoading] = useState(false);
  const [idempotencyKey] = useState(generateIdempotencyKey());

  if (!train || !seatClass) {
    navigate(ROUTES.HOME);
    return null;
  }

  const handlePassengerChange = (index, updated) => {
    const next = [...passengers];
    next[index] = updated;
    setPassengers(next);
  };

  const addPassenger = () => {
    if (passengers.length >= MAX_PASSENGERS) {
      showError(`Maximum ${MAX_PASSENGERS} passengers allowed`);
      return;
    }
    setPassengers([...passengers, { name: '', age: '', gender: '' }]);
  };

  const removePassenger = (index) => {
    if (passengers.length === 1) return;
    setPassengers(passengers.filter((_, i) => i !== index));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    for (const p of passengers) {
      if (!p.name || !p.age || !p.gender) {
        showError('Please fill all passenger details');
        return;
      }
    }

    setLoading(true);
    try {
      const payload = {
        trainId: train.trainId,
        source,
        destination,
        journeyDate,
        seatClass,
        passengers: passengers.map((p) => ({
          name: p.name.trim(),
          age: parseInt(p.age, 10),
          gender: p.gender,
        })),
        idempotencyKey,
      };

      const response = await bookingApi.create(payload);
      const booking = response.data;

      showSuccess('Booking created. Proceed to payment.');
      navigate(ROUTES.PAYMENT.replace(':pnr', booking.pnr), {
        state: { booking },
      });
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <BookingTimeline currentStep="passengers" />

      <form onSubmit={handleSubmit} className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="font-display text-xl font-bold text-[var(--color-text-primary)]">
              Passenger Details
            </h2>
            <Button
              type="button"
              variant="secondary"
              size="sm"
              onClick={addPassenger}
            >
              + Add Passenger
            </Button>
          </div>

          {passengers.map((passenger, index) => (
            <PassengerForm
              key={index}
              passenger={passenger}
              index={index}
              onChange={handlePassengerChange}
              onRemove={removePassenger}
              canRemove={passengers.length > 1}
            />
          ))}
        </div>

        <div>
          <div className="sticky top-24 space-y-4">
            <BookingSummary
              train={train}
              source={source}
              destination={destination}
              journeyDate={journeyDate}
              seatClass={seatClass}
              passengers={passengers}
            />
            <Button type="submit" fullWidth size="lg" loading={loading}>
              Continue to Payment
            </Button>
          </div>
        </div>
      </form>
    </div>
  );
};