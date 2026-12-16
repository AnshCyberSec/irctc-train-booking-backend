import { useState, useCallback } from 'react';
import { useToast } from './useToast';
import { extractErrorMessage } from '../utils/errorHandler';

export const useApi = (apiFunction, options = {}) => {
  const { showError, showSuccess } = useToast();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [data, setData] = useState(null);

  const execute = useCallback(async (...args) => {
    setLoading(true);
    setError(null);

    try {
      const response = await apiFunction(...args);
      setData(response);
      if (options.successMessage) {
        showSuccess(options.successMessage);
      }
      return response;
    } catch (err) {
      const message = extractErrorMessage(err);
      setError(message);
      if (!options.silent) {
        showError(message);
      }
      throw err;
    } finally {
      setLoading(false);
    }
  }, [apiFunction, options.successMessage, options.silent, showError, showSuccess]);

  return { execute, loading, error, data };
};