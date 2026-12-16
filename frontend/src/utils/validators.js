import { z } from 'zod';

export const registerSchema = z.object({
  fullName: z
    .string()
    .min(2, 'Full name must be at least 2 characters')
    .max(100, 'Full name must be at most 100 characters'),
  email: z.string().email('Please enter a valid email address'),
  password: z
    .string()
    .min(8, 'Password must be at least 8 characters')
    .max(72, 'Password must be at most 72 characters')
    .regex(/[a-z]/, 'Must contain at least one lowercase letter')
    .regex(/[A-Z]/, 'Must contain at least one uppercase letter')
    .regex(/\d/, 'Must contain at least one number')
    .regex(/[@$!%*?&]/, 'Must contain at least one special character'),
  phone: z
    .string()
    .regex(/^[6-9]\d{9}$/, 'Please enter a valid 10-digit Indian mobile number'),
});

export const loginSchema = z.object({
  email: z.string().email('Please enter a valid email address'),
  password: z.string().min(1, 'Password is required'),
});

export const passengerSchema = z.object({
  name: z
    .string()
    .min(2, 'Passenger name must be at least 2 characters')
    .max(100, 'Passenger name must be at most 100 characters'),
  age: z
    .number({ invalid_type_error: 'Age must be a number' })
    .min(1, 'Age must be at least 1')
    .max(120, 'Age must be at most 120'),
  gender: z.enum(['MALE', 'FEMALE', 'OTHER'], {
    errorMap: () => ({ message: 'Please select a gender' }),
  }),
});

export const trainSearchSchema = z.object({
  source: z.string().min(2, 'Please select a source station'),
  destination: z.string().min(2, 'Please select a destination station'),
  journeyDate: z.string().min(1, 'Please select a journey date'),
});

export const seatAvailabilitySchema = z.object({
  trainId: z.number(),
  source: z.string().min(2, 'Source is required'),
  destination: z.string().min(2, 'Destination is required'),
  journeyDate: z.string().min(1, 'Journey date is required'),
  seatClass: z.enum(['SL', '_3A', '_2A', '_1A', 'CC', 'EC'], {
    errorMap: () => ({ message: 'Please select a seat class' }),
  }),
});

export const generateIdempotencyKey = () => {
  return `req-${Date.now()}-${Math.random().toString(36).substring(2, 15)}`;
};