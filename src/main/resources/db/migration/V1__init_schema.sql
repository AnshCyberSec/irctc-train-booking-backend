-- ============================================
-- USERS
-- ============================================
CREATE TABLE users (
                       id          BIGSERIAL PRIMARY KEY,
                       full_name   VARCHAR(100) NOT NULL,
                       email       VARCHAR(150) NOT NULL,
                       password    VARCHAR(255) NOT NULL,
                       phone       VARCHAR(15)  NOT NULL,
                       role        VARCHAR(20)  NOT NULL,
                       enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
                       created_at  TIMESTAMP    NOT NULL,
                       updated_at  TIMESTAMP    NOT NULL,
                       version     BIGINT       NOT NULL DEFAULT 0,
                       CONSTRAINT uk_users_email UNIQUE (email)
);

-- ============================================
-- REFRESH TOKENS
-- ============================================
CREATE TABLE refresh_tokens (
                                id          BIGSERIAL PRIMARY KEY,
                                user_id     BIGINT       NOT NULL,
                                token       VARCHAR(500) NOT NULL,
                                expires_at  TIMESTAMP    NOT NULL,
                                revoked     BOOLEAN      NOT NULL DEFAULT FALSE,
                                created_at  TIMESTAMP    NOT NULL,
                                updated_at  TIMESTAMP    NOT NULL,
                                version     BIGINT       NOT NULL DEFAULT 0,
                                CONSTRAINT uk_refresh_token UNIQUE (token),
                                CONSTRAINT fk_refresh_token_user FOREIGN KEY (user_id) REFERENCES users (id)
);
CREATE INDEX idx_refresh_token_user ON refresh_tokens (user_id);

-- ============================================
-- STATIONS
-- ============================================
CREATE TABLE stations (
                          id          BIGSERIAL PRIMARY KEY,
                          code        VARCHAR(10)  NOT NULL,
                          name        VARCHAR(100) NOT NULL,
                          city        VARCHAR(100) NOT NULL,
                          state       VARCHAR(100) NOT NULL,
                          created_at  TIMESTAMP    NOT NULL,
                          updated_at  TIMESTAMP    NOT NULL,
                          version     BIGINT       NOT NULL DEFAULT 0,
                          CONSTRAINT uk_station_code UNIQUE (code)
);

-- ============================================
-- TRAINS
-- ============================================
CREATE TABLE trains (
                        id              BIGSERIAL PRIMARY KEY,
                        train_number    VARCHAR(10)  NOT NULL,
                        train_name      VARCHAR(150) NOT NULL,
                        source          VARCHAR(100) NOT NULL,
                        destination     VARCHAR(100) NOT NULL,
                        departure_time  TIME         NOT NULL,
                        arrival_time    TIME         NOT NULL,
                        total_seats     INTEGER      NOT NULL,
                        active          BOOLEAN      NOT NULL DEFAULT TRUE,
                        created_at      TIMESTAMP    NOT NULL,
                        updated_at      TIMESTAMP    NOT NULL,
                        version         BIGINT       NOT NULL DEFAULT 0,
                        CONSTRAINT uk_train_number UNIQUE (train_number)
);

-- ============================================
-- TRAIN STOPS
-- ============================================
CREATE TABLE train_stops (
                             id               BIGSERIAL PRIMARY KEY,
                             train_id         BIGINT  NOT NULL,
                             station_id       BIGINT  NOT NULL,
                             sequence_number  INTEGER NOT NULL,
                             arrival_time     TIME,
                             departure_time   TIME,
                             day_offset       INTEGER NOT NULL DEFAULT 0,
                             created_at       TIMESTAMP NOT NULL,
                             updated_at       TIMESTAMP NOT NULL,
                             version          BIGINT    NOT NULL DEFAULT 0,
                             CONSTRAINT fk_train_stop_train   FOREIGN KEY (train_id)   REFERENCES trains (id),
                             CONSTRAINT fk_train_stop_station FOREIGN KEY (station_id) REFERENCES stations (id),
                             CONSTRAINT uk_train_stop_seq UNIQUE (train_id, sequence_number)
);
CREATE INDEX idx_train_stop_train_station ON train_stops (train_id, station_id);
CREATE INDEX idx_train_stop_train_seq     ON train_stops (train_id, sequence_number);

-- ============================================
-- TRAIN SCHEDULES
-- ============================================
CREATE TABLE train_schedules (
                                 id            BIGSERIAL PRIMARY KEY,
                                 train_id      BIGINT NOT NULL,
                                 journey_date  DATE   NOT NULL,
                                 created_at    TIMESTAMP NOT NULL,
                                 updated_at    TIMESTAMP NOT NULL,
                                 version       BIGINT    NOT NULL DEFAULT 0,
                                 CONSTRAINT fk_train_schedule_train FOREIGN KEY (train_id) REFERENCES trains (id),
                                 CONSTRAINT uk_train_schedule UNIQUE (train_id, journey_date)
);
CREATE INDEX idx_train_schedule_train_date ON train_schedules (train_id, journey_date);

-- ============================================
-- SEATS
-- ============================================
CREATE TABLE seats (
                       id           BIGSERIAL PRIMARY KEY,
                       train_id     BIGINT      NOT NULL,
                       coach        VARCHAR(5)  NOT NULL,
                       seat_number  INTEGER     NOT NULL,
                       seat_class   VARCHAR(10) NOT NULL,
                       seat_type    VARCHAR(15) NOT NULL,
                       created_at   TIMESTAMP   NOT NULL,
                       updated_at   TIMESTAMP   NOT NULL,
                       version      BIGINT      NOT NULL DEFAULT 0,
                       CONSTRAINT fk_seat_train FOREIGN KEY (train_id) REFERENCES trains (id),
                       CONSTRAINT uk_seat_train_coach_number UNIQUE (train_id, coach, seat_number)
);
CREATE INDEX idx_seat_train_class ON seats (train_id, seat_class);

-- ============================================
-- BOOKINGS
-- ============================================
CREATE TABLE bookings (
                          id                BIGSERIAL PRIMARY KEY,
                          pnr               VARCHAR(10)    NOT NULL,
                          user_id           BIGINT         NOT NULL,
                          train_id          BIGINT         NOT NULL,
                          journey_date      DATE           NOT NULL,
                          source_seq        INTEGER        NOT NULL,
                          destination_seq   INTEGER        NOT NULL,
                          source_code       VARCHAR(10)    NOT NULL,
                          destination_code  VARCHAR(10)    NOT NULL,
                          status            VARCHAR(20)    NOT NULL,
                          total_fare        NUMERIC(10, 2) NOT NULL,
                          created_at        TIMESTAMP      NOT NULL,
                          updated_at        TIMESTAMP      NOT NULL,
                          version           BIGINT         NOT NULL DEFAULT 0,
                          CONSTRAINT uk_booking_pnr UNIQUE (pnr),
                          CONSTRAINT fk_booking_user  FOREIGN KEY (user_id)  REFERENCES users (id),
                          CONSTRAINT fk_booking_train FOREIGN KEY (train_id) REFERENCES trains (id)
);
CREATE INDEX idx_booking_user_created        ON bookings (user_id, created_at);
CREATE INDEX idx_booking_train_date_status   ON bookings (train_id, journey_date, status);

-- ============================================
-- PASSENGERS
-- ============================================
CREATE TABLE passengers (
                            id           BIGSERIAL PRIMARY KEY,
                            booking_id   BIGINT       NOT NULL,
                            name         VARCHAR(100) NOT NULL,
                            age          INTEGER      NOT NULL,
                            gender       VARCHAR(10)  NOT NULL,
                            seat_number  VARCHAR(10),
                            created_at   TIMESTAMP    NOT NULL,
                            updated_at   TIMESTAMP    NOT NULL,
                            version      BIGINT       NOT NULL DEFAULT 0,
                            CONSTRAINT fk_passenger_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE
);

-- ============================================
-- BOOKING SEATS (segment allocation)
-- ============================================
CREATE TABLE booking_seats (
                               id          BIGSERIAL PRIMARY KEY,
                               booking_id  BIGINT  NOT NULL,
                               seat_id     BIGINT  NOT NULL,
                               from_seq    INTEGER NOT NULL,
                               to_seq      INTEGER NOT NULL,
                               created_at  TIMESTAMP NOT NULL,
                               updated_at  TIMESTAMP NOT NULL,
                               version     BIGINT    NOT NULL DEFAULT 0,
                               CONSTRAINT fk_bs_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE,
                               CONSTRAINT fk_bs_seat    FOREIGN KEY (seat_id)    REFERENCES seats (id)
);
CREATE INDEX idx_booking_seat_seat    ON booking_seats (seat_id);
CREATE INDEX idx_booking_seat_booking ON booking_seats (booking_id);

-- ============================================
-- PAYMENTS
-- ============================================
CREATE TABLE payments (
                          id                BIGSERIAL PRIMARY KEY,
                          booking_id        BIGINT         NOT NULL,
                          idempotency_key   VARCHAR(64)    NOT NULL,
                          amount            NUMERIC(10, 2) NOT NULL,
                          status            VARCHAR(20)    NOT NULL,
                          failure_reason    VARCHAR(255),
                          created_at        TIMESTAMP      NOT NULL,
                          updated_at        TIMESTAMP      NOT NULL,
                          version           BIGINT         NOT NULL DEFAULT 0,
                          CONSTRAINT uk_payment_idempotency UNIQUE (idempotency_key),
                          CONSTRAINT fk_payment_booking FOREIGN KEY (booking_id) REFERENCES bookings (id)
);