import { createContext, useContext, useState, useCallback } from 'react';
import toast, { Toaster } from 'react-hot-toast';

const ToastContext = createContext(null);

export const ToastProvider = ({ children }) => {
  const showSuccess = useCallback((message) => {
    toast.success(message, {
      style: {
        background: '#1E293B',
        color: '#F8FAFC',
        border: '1px solid #10B981',
      },
    });
  }, []);

  const showError = useCallback((message) => {
    toast.error(message, {
      style: {
        background: '#1E293B',
        color: '#F8FAFC',
        border: '1px solid #EF4444',
      },
    });
  }, []);

  const showInfo = useCallback((message) => {
    toast(message, {
      style: {
        background: '#1E293B',
        color: '#F8FAFC',
        border: '1px solid #3B82F6',
      },
    });
  }, []);

  const value = { showSuccess, showError, showInfo };

  return (
    <ToastContext.Provider value={value}>
      {children}
      <Toaster position="top-right" toastOptions={{ duration: 3000 }} />
    </ToastContext.Provider>
  );
};

export const useToastContext = () => {
  const context = useContext(ToastContext);
  if (!context) {
    throw new Error('useToastContext must be used within ToastProvider');
  }
  return context;
};