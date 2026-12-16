import { Toaster } from 'react-hot-toast';

export const ToastContainer = () => {
  return (
    <Toaster
      position="top-right"
      toastOptions={{
        duration: 3000,
        style: {
          background: '#1E293B',
          color: '#F8FAFC',
          border: '1px solid #2D3A4F',
          borderRadius: '0.5rem',
          fontSize: '0.875rem',
          padding: '12px 16px',
        },
        success: {
          style: {
            border: '1px solid #10B981',
          },
          iconTheme: {
            primary: '#10B981',
            secondary: '#1E293B',
          },
        },
        error: {
          style: {
            border: '1px solid #EF4444',
          },
          iconTheme: {
            primary: '#EF4444',
            secondary: '#1E293B',
          },
        },
      }}
    />
  );
};