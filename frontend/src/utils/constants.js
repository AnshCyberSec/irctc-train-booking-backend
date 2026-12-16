export const ROLES = {
  USER: 'USER',
  ADMIN: 'ADMIN',
};

export const BOOKING_STATUS = {
  PENDING: 'PENDING',
  CONFIRMED: 'CONFIRMED',
  CANCELLED: 'CANCELLED',
  FAILED: 'FAILED',
};

export const BOOKING_STATUS_CONFIG = {
  CONFIRMED: { label: 'Confirmed', color: 'success' },
  CANCELLED: { label: 'Cancelled', color: 'error' },
  PENDING: { label: 'Pending', color: 'warning' },
  FAILED: { label: 'Failed', color: 'error' },
};

export const SEAT_CLASSES = [
  { value: 'SL', label: 'Sleeper (SL)', multiplier: 1 },
  { value: '_3A', label: 'AC 3 Tier (3A)', multiplier: 3 },
  { value: '_2A', label: 'AC 2 Tier (2A)', multiplier: 4 },
  { value: '_1A', label: 'AC First Class (1A)', multiplier: 6 },
  { value: 'CC', label: 'Chair Car (CC)', multiplier: 2.4 },
  { value: 'EC', label: 'Executive Chair Car (EC)', multiplier: 7 },
];

export const SEAT_CLASS_LABELS = {
  SL: 'SL',
  _3A: '3A',
  _2A: '2A',
  _1A: '1A',
  CC: 'CC',
  EC: 'EC',
};

export const GENDERS = [
  { value: 'MALE', label: 'Male' },
  { value: 'FEMALE', label: 'Female' },
  { value: 'OTHER', label: 'Other' },
];

export const POPULAR_STATIONS = [
  { code: 'NDLS', name: 'New Delhi', city: 'New Delhi' },
  { code: 'BCT', name: 'Mumbai Central', city: 'Mumbai' },
  { code: 'MAS', name: 'Chennai Central', city: 'Chennai' },
  { code: 'HWH', name: 'Howrah Junction', city: 'Kolkata' },
  { code: 'SBC', name: 'KSR Bengaluru', city: 'Bengaluru' },
  { code: 'SC', name: 'Secunderabad', city: 'Hyderabad' },
  { code: 'ADI', name: 'Ahmedabad Junction', city: 'Ahmedabad' },
  { code: 'PNBE', name: 'Patna Junction', city: 'Patna' },
  { code: 'LKO', name: 'Lucknow Charbagh', city: 'Lucknow' },
  { code: 'JP', name: 'Jaipur Junction', city: 'Jaipur' },
];

export const MAX_PASSENGERS = 6;

export const ROUTES = {
  HOME: '/',
  LOGIN: '/login',
  REGISTER: '/register',
  TRAIN_SEARCH: '/trains/search',
  SEAT_AVAILABILITY: '/seats/:trainId',
  BOOKING: '/booking/:trainId',
  PAYMENT: '/payment/:pnr',
  BOOKING_CONFIRMATION: '/booking/confirmation/:pnr',
  PNR_STATUS: '/pnr-status',
  MY_BOOKINGS: '/my-bookings',
  BOOKING_DETAILS: '/bookings/:pnr',
  PROFILE: '/profile',
  ADMIN_DASHBOARD: '/admin',
  ADMIN_TRAINS: '/admin/trains',
  ADMIN_TRAIN_FORM: '/admin/trains/new',
  ADMIN_TRAIN_EDIT: '/admin/trains/:trainId/edit',
};

export const QUERY_KEYS = {
  TRAIN_SEARCH: 'trainSearch',
  SEAT_AVAILABILITY: 'seatAvailability',
  BOOKINGS: 'bookings',
  BOOKING_DETAILS: 'bookingDetails',
  PNR_STATUS: 'pnrStatus',
  MY_BOOKINGS: 'myBookings',
  ADMIN_TRAINS: 'adminTrains',
};