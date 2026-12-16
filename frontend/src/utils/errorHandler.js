export const extractErrorMessage = (error) => {
  if (!error) return 'Something went wrong. Please try again.';

  if (error.response) {
    const { data } = error.response;
    if (data?.message) return data.message;
    if (data?.error) return data.error;
    if (typeof data === 'string') return data;

    const status = error.response.status;
    switch (status) {
      case 400: return 'Invalid request. Please check your input.';
      case 401: return 'Your session has expired. Please login again.';
      case 403: return 'You do not have permission to perform this action.';
      case 404: return 'Resource not found.';
      case 409: return 'Conflict detected. Please refresh and try again.';
      case 500: return 'Server error. Please try again later.';
      default: return 'Something went wrong. Please try again.';
    }
  }

  if (error.request) {
    return 'Network error. Please check your connection.';
  }

  return error.message || 'Something went wrong. Please try again.';
};

export const getErrorStatus = (error) => {
  return error?.response?.status || null;
};

export const isNetworkError = (error) => {
  return !error?.response && !!error?.request;
};

export const isAuthError = (error) => {
  const status = getErrorStatus(error);
  return status === 401 || status === 403;
};

export const isValidationError = (error) => {
  return getErrorStatus(error) === 400;
};