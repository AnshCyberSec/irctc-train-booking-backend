import api from './axios';

export const seatApi = {
  getAvailability: async (payload) => {
    const { data } = await api.post('/seats/availability', payload);
    return data;
  },

  getAllClassesAvailability: async (params) => {
    const { data } = await api.get('/seats/availability/all-classes', { params });
    return data;
  },
};