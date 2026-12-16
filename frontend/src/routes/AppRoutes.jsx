import { Routes, Route, Navigate } from 'react-router-dom';
import { ProtectedRoute } from '../components/layout/ProtectedRoute';
import { Home } from '../pages/Home';
import { Login } from '../pages/Login';
import { Register } from '../pages/Register';
import { TrainSearchResults } from '../pages/TrainSearchResults';
import { SeatAvailability } from '../pages/SeatAvailability';
import { BookingPage } from '../pages/BookingPage';
import { PaymentPage } from '../pages/PaymentPage';
import { BookingConfirmation } from '../pages/BookingConfirmation';
import { PnrStatus } from '../pages/PnrStatus';
import { MyBookings } from '../pages/MyBookings';
import { BookingDetails } from '../pages/BookingDetails';
import { Profile } from '../pages/Profile';
import { NotFound } from '../pages/NotFound';
import { AdminDashboard } from '../pages/admin/AdminDashboard';
import { AdminTrains } from '../pages/admin/AdminTrains';
import { AdminTrainForm } from '../pages/admin/AdminTrainForm';
import { ROUTES } from '../utils/constants';

export const AppRoutes = () => {
  return (
    <Routes>
      {/* Public routes */}
      <Route path={ROUTES.HOME} element={<Home />} />
      <Route path={ROUTES.LOGIN} element={<Login />} />
      <Route path={ROUTES.REGISTER} element={<Register />} />
      <Route path={ROUTES.PNR_STATUS} element={<PnrStatus />} />
      <Route path={ROUTES.TRAIN_SEARCH} element={<TrainSearchResults />} />

      {/* Protected user routes */}
      <Route
        path={ROUTES.SEAT_AVAILABILITY}
        element={
          <ProtectedRoute>
            <SeatAvailability />
          </ProtectedRoute>
        }
      />
      <Route
        path={ROUTES.BOOKING}
        element={
          <ProtectedRoute>
            <BookingPage />
          </ProtectedRoute>
        }
      />
      <Route
        path={ROUTES.PAYMENT}
        element={
          <ProtectedRoute>
            <PaymentPage />
          </ProtectedRoute>
        }
      />
      <Route
        path={ROUTES.BOOKING_CONFIRMATION}
        element={
          <ProtectedRoute>
            <BookingConfirmation />
          </ProtectedRoute>
        }
      />
      <Route
        path={ROUTES.MY_BOOKINGS}
        element={
          <ProtectedRoute>
            <MyBookings />
          </ProtectedRoute>
        }
      />
      <Route
        path={ROUTES.BOOKING_DETAILS}
        element={
          <ProtectedRoute>
            <BookingDetails />
          </ProtectedRoute>
        }
      />
      <Route
        path={ROUTES.PROFILE}
        element={
          <ProtectedRoute>
            <Profile />
          </ProtectedRoute>
        }
      />

      {/* Admin routes */}
      <Route
        path={ROUTES.ADMIN_DASHBOARD}
        element={
          <ProtectedRoute requireAdmin>
            <AdminDashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path={ROUTES.ADMIN_TRAINS}
        element={
          <ProtectedRoute requireAdmin>
            <AdminTrains />
          </ProtectedRoute>
        }
      />
      <Route
        path={ROUTES.ADMIN_TRAIN_FORM}
        element={
          <ProtectedRoute requireAdmin>
            <AdminTrainForm />
          </ProtectedRoute>
        }
      />
      <Route
        path={ROUTES.ADMIN_TRAIN_EDIT}
        element={
          <ProtectedRoute requireAdmin>
            <AdminTrainForm />
          </ProtectedRoute>
        }
      />

      {/* 404 */}
      <Route path="/404" element={<NotFound />} />
      <Route path="*" element={<Navigate to="/404" replace />} />
    </Routes>
  );
};