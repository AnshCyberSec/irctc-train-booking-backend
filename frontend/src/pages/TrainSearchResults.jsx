import { useEffect, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { trainApi } from '../api/train.api';
import { TrainCard } from '../components/train/TrainCard';
import { Loader } from '../components/common/Loader';
import { EmptyState } from '../components/common/EmptyState';
import { Pagination } from '../components/common/Pagination';
import { useToast } from '../hooks/useToast';
import { extractErrorMessage } from '../utils/errorHandler';
import { formatDate } from '../utils/formatters';
import { ROUTES } from '../utils/constants';

export const TrainSearchResults = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const { showError } = useToast();

  const { source, destination, journeyDate } = location.state || {};

  const [trains, setTrains] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    if (!source || !destination || !journeyDate) {
      navigate(ROUTES.HOME);
      return;
    }
    fetchTrains(0);
  }, []);

  const fetchTrains = async (pageNumber) => {
    setLoading(true);
    try {
      const response = await trainApi.search(
        { source, destination, journeyDate },
        { page: pageNumber, size: 10 }
      );
      const data = response.data;
      setTrains(data.content || []);
      setTotalPages(data.totalPages || 0);
      setPage(pageNumber);
    } catch (err) {
      showError(extractErrorMessage(err));
      setTrains([]);
    } finally {
      setLoading(false);
    }
  };

  const handleSelectTrain = (train) => {
    navigate(ROUTES.SEAT_AVAILABILITY.replace(':trainId', train.trainId), {
      state: { train, source, destination, journeyDate },
    });
  };

  if (loading) return <Loader text="Finding trains..." />;

  return (
    <div className="max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="mb-6">
        <h1 className="font-display text-2xl font-bold text-[var(--color-text-primary)] mb-1">
          Trains from {source} to {destination}
        </h1>
        <p className="text-sm text-[var(--color-text-secondary)]">
          {formatDate(journeyDate)} · {trains.length} train(s) found
        </p>
      </div>

      {trains.length === 0 ? (
        <EmptyState
          title="No trains found"
          description="Try a different date or route."
          actionLabel="New Search"
          onAction={() => navigate(ROUTES.HOME)}
        />
      ) : (
        <>
          <div className="space-y-4">
            {trains.map((train) => (
              <TrainCard key={train.trainId} train={train} onSelect={handleSelectTrain} />
            ))}
          </div>
          <Pagination page={page} totalPages={totalPages} onPageChange={fetchTrains} />
        </>
      )}
    </div>
  );
};