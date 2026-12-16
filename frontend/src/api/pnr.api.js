import api from './axios';

export const pnrApi = {
  getStatus: async (pnr) => {
    const { data } = await api.get(`/pnr/${pnr}`);
    return data;
  },
};