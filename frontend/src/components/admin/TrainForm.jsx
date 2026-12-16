import { Input } from '../common/Input';
import { Select } from '../common/Select';
import { Button } from '../common/Button';
import { StopListEditor } from './StopListEditor';
import { POPULAR_STATIONS } from '../../utils/constants';

const stationOptions = POPULAR_STATIONS.map((s) => ({
  value: s.code,
  label: `${s.code} - ${s.name}`,
}));

export const TrainForm = ({ formData, onChange, onSubmit, loading, isEdit = false }) => {
  const handleField = (field, value) => {
    onChange({ ...formData, [field]: value });
  };

  return (
    <form onSubmit={onSubmit} className="space-y-5">
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <Input
          label="Train Number"
          value={formData.trainNumber || ''}
          onChange={(e) => handleField('trainNumber', e.target.value)}
          placeholder="e.g. 12301"
          disabled={isEdit}
          required
        />
        <Input
          label="Train Name"
          value={formData.trainName || ''}
          onChange={(e) => handleField('trainName', e.target.value)}
          placeholder="e.g. Rajdhani Express"
          required
        />
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <Select
          label="Source Station"
          value={formData.source || ''}
          onChange={(e) => handleField('source', e.target.value)}
          options={stationOptions}
          disabled={isEdit}
          required
        />
        <Select
          label="Destination Station"
          value={formData.destination || ''}
          onChange={(e) => handleField('destination', e.target.value)}
          options={stationOptions}
          disabled={isEdit}
          required
        />
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <Input
          label="Departure Time"
          type="time"
          value={formData.departureTime || ''}
          onChange={(e) => handleField('departureTime', e.target.value)}
          required
        />
        <Input
          label="Arrival Time"
          type="time"
          value={formData.arrivalTime || ''}
          onChange={(e) => handleField('arrivalTime', e.target.value)}
          required
        />
        <Input
          label="Total Seats"
          type="number"
          value={formData.totalSeats || ''}
          onChange={(e) => handleField('totalSeats', parseInt(e.target.value) || 0)}
          min="1"
          required
        />
      </div>

      {!isEdit && (
        <StopListEditor
          stops={formData.stops || []}
          onChange={(stops) => handleField('stops', stops)}
        />
      )}

      <div className="flex justify-end">
        <Button type="submit" loading={loading}>
          {isEdit ? 'Update Train' : 'Create Train'}
        </Button>
      </div>
    </form>
  );
};