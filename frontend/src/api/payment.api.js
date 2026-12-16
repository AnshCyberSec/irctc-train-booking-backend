import api from './axios';

export const paymentApi = {
  process: async (payload) => {
    const { data } = await api.post('/payments', payload);
    return data;
  },
};