import api from './axios';

export const trainApi = {
  search: async (payload, params = {}) => {
    const { data } = await api.post('/trains/search', payload, { params });
    return data;
  },

  getById: async (trainId) => {
    const { data } = await api.get(`/admin/trains/${trainId}`);
    return data;
  },

  getAll: async (params = {}) => {
    const { data } = await api.get('/admin/trains', { params });
    return data;
  },

  create: async (payload) => {
    const { data } = await api.post('/admin/trains', payload);
    return data;
  },

  update: async (trainId, payload) => {
    const { data } = await api.put(`/admin/trains/${trainId}`, payload);
    return data;
  },

  deactivate: async (trainId) => {
    const { data } = await api.patch(`/admin/trains/${trainId}/deactivate`);
    return data;
  },
};