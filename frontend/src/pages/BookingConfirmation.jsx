import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { pnrApi } from '../api/pnr.api';
import { PaymentSuccess } from '../components/payment/PaymentSuccess';
import { BookingTimeline } from '../components/booking/BookingTimeline';
import { Loader } from '../components/common/Loader';
import { useToast } from '../hooks/useToast';
import { extractErrorMessage } from '../utils/errorHandler';
import { ROUTES } from '../utils/constants';

export const BookingConfirmation = () => {
  const { pnr } = useParams();
  const navigate = useNavigate();
  const { showError } = useToast();

  const [booking, setBooking] = useState(null);
  const [payment, setPayment] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchBooking = async () => {
      setLoading(true);
      try {
        const response = await pnrApi.getStatus(pnr);
        setBooking(response.data);
        setPayment({ amount: response.data.totalFare });
      } catch (err) {
        showError(extractErrorMessage(err));
        navigate(ROUTES.HOME);
      } finally {
        setLoading(false);
      }
    };
    if (pnr) fetchBooking();
  }, [pnr]);

  if (loading) return <Loader text="Fetching booking details..." />;

  return (
    <div className="max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <BookingTimeline currentStep="confirmation" />
      <div className="max-w-2xl mx-auto">
        <PaymentSuccess payment={payment} pnr={pnr} />
      </div>
    </div>
  );
};