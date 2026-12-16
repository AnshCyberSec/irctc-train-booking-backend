import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { trainApi } from '../../api/train.api';
import { Sidebar } from '../../components/layout/Sidebar';
import { TrainForm } from '../../components/admin/TrainForm';
import { Button } from '../../components/common/Button';
import { Loader } from '../../components/common/Loader';
import { useToast } from '../../hooks/useToast';
import { extractErrorMessage } from '../../utils/errorHandler';
import { ROUTES } from '../../utils/constants';

const defaultForm = {
  trainNumber: '',
  trainName: '',
  source: '',
  destination: '',
  departureTime: '',
  arrivalTime: '',
  totalSeats: 100,
  stops: [
    { stationCode: '', sequenceNumber: 1, arrivalTime: '', departureTime: '', dayOffset: 0 },
  ],
};

export const AdminTrainForm = () => {
  const { trainId } = useParams();
  const navigate = useNavigate();
  const { showSuccess, showError } = useToast();

  const isEdit = !!trainId;
  const [formData, setFormData] = useState(defaultForm);
  const [loading, setLoading] = useState(isEdit);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (isEdit) fetchTrain();
  }, [trainId]);

  const fetchTrain = async () => {
    setLoading(true);
    try {
      const response = await trainApi.getById(trainId);
      const data = response.data;
      setFormData({
        trainNumber: data.trainNumber,
        trainName: data.trainName,
        source: data.source,
        destination: data.destination,
        departureTime: data.departureTime?.slice(0, 5) || '',
        arrivalTime: data.arrivalTime?.slice(0, 5) || '',
        totalSeats: data.totalSeats,
        stops: data.stops || [],
      });
    } catch (err) {
      showError(extractErrorMessage(err));
      navigate(ROUTES.ADMIN_TRAINS);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      if (isEdit) {
        const payload = {
          trainName: formData.trainName,
          departureTime: formData.departureTime,
          arrivalTime: formData.arrivalTime,
        };
        await trainApi.update(trainId, payload);
        showSuccess('Train updated successfully');
      } else {
        await trainApi.create(formData);
        showSuccess('Train created successfully');
      }
      navigate(ROUTES.ADMIN_TRAINS);
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="flex">
      <Sidebar />

      <div className="flex-1 max-w-[var(--max-width)] mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-6">
          <h1 className="font-display text-2xl font-bold text-[var(--color-text-primary)] mb-1">
            {isEdit ? 'Edit Train' : 'Create Train'}
          </h1>
          <p className="text-sm text-[var(--color-text-secondary)]">
            {isEdit ? 'Update train details' : 'Add a new train to the system'}
          </p>
        </div>

        <div className="glass-card p-6 max-w-3xl">
          {loading ? (
            <Loader text="Loading train..." />
          ) : (
            <TrainForm
              formData={formData}
              onChange={setFormData}
              onSubmit={handleSubmit}
              loading={saving}
              isEdit={isEdit}
            />
          )}
        </div>

        <div className="mt-4">
          <Button variant="ghost" onClick={() => navigate(ROUTES.ADMIN_TRAINS)}>
            ← Back to Trains
          </Button>
        </div>
      </div>
    </div>
  );
};