import api from './axios';

export const bookingApi = {
  create: async (payload) => {
    const { data } = await api.post('/bookings', payload);
    return data;
  },

  getMyBookings: async (params = {}) => {
    const { data } = await api.get('/bookings/me', { params });
    return data;
  },

  cancel: async (pnr) => {
    const { data } = await api.post(`/bookings/${pnr}/cancel`);
    return data;
  },
};