ALTER TABLE bookings ADD COLUMN idempotency_key VARCHAR(64);


UPDATE bookings SET idempotency_key = 'legacy_' || id::text WHERE idempotency_key IS NULL;

ALTER TABLE bookings ALTER COLUMN idempotency_key SET NOT NULL;
ALTER TABLE bookings ADD CONSTRAINT uk_booking_idempotency UNIQUE (idempotency_key);


