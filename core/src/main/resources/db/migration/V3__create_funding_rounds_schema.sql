-- =============================================================================
-- V3__create_funding_rounds_schema.sql
--
-- Creates the funding_rounds table and links it to set_aside_applications.
-- Managed by Flyway — do NOT modify after it has been applied.
-- To alter the schema, create a new versioned migration (V4__...).
-- =============================================================================

-- ---------------------------------------------------------------------------
-- Sequence
-- ---------------------------------------------------------------------------
CREATE SEQUENCE IF NOT EXISTS funding_rounds_id_seq
    START WITH 1
    INCREMENT BY 10
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- ---------------------------------------------------------------------------
-- funding_rounds
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS funding_rounds (
    id               BIGINT        NOT NULL DEFAULT nextval('funding_rounds_id_seq'),
    name             VARCHAR(255)  NOT NULL,
    fiscal_year      INTEGER       NOT NULL,
    description      TEXT,
    open_date        DATE,
    close_date       DATE,
    total_budget     NUMERIC(19,2) NOT NULL DEFAULT 0,
    total_allocated  NUMERIC(19,2) NOT NULL DEFAULT 0,
    status           VARCHAR(20)   NOT NULL DEFAULT 'UPCOMING'
                         CONSTRAINT chk_funding_round_status
                         CHECK (status IN ('UPCOMING','OPEN','CLOSED','CANCELLED')),
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by       VARCHAR(50)              NOT NULL DEFAULT 'system',
    updated_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_by       VARCHAR(50)              NOT NULL DEFAULT 'system',

    CONSTRAINT pk_funding_rounds PRIMARY KEY (id)
);

COMMENT ON TABLE  funding_rounds                  IS 'Set-aside program funding rounds — each round covers one fiscal year cycle.';
COMMENT ON COLUMN funding_rounds.fiscal_year      IS 'Four-digit fiscal year (e.g. 2025).';
COMMENT ON COLUMN funding_rounds.total_budget     IS 'Total amount budgeted for this round in USD.';
COMMENT ON COLUMN funding_rounds.total_allocated  IS 'Running total of all approved/submitted reservation amounts in USD.';
COMMENT ON COLUMN funding_rounds.status           IS 'Lifecycle: UPCOMING → OPEN → CLOSED | CANCELLED.';

CREATE INDEX IF NOT EXISTS idx_funding_rounds_fiscal_year ON funding_rounds (fiscal_year);
CREATE INDEX IF NOT EXISTS idx_funding_rounds_status      ON funding_rounds (status);

-- ---------------------------------------------------------------------------
-- Add funding_round_id FK to set_aside_applications (nullable — existing rows
-- have no associated round; new reservations always reference a round).
-- ---------------------------------------------------------------------------
ALTER TABLE set_aside_applications
    ADD COLUMN IF NOT EXISTS funding_round_id BIGINT
        REFERENCES funding_rounds(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE;

COMMENT ON COLUMN set_aside_applications.funding_round_id IS 'FK to the funding round under which this reservation was submitted.';

CREATE INDEX IF NOT EXISTS idx_set_aside_app_funding_round
    ON set_aside_applications (funding_round_id);

-- ---------------------------------------------------------------------------
-- Seed demo funding rounds so the UI has data immediately after migration
-- ---------------------------------------------------------------------------
INSERT INTO funding_rounds (name, fiscal_year, description, open_date, close_date, total_budget, total_allocated, status)
VALUES
  (
    'FY 2025 Set-Aside Program',
    2025,
    'The FY 2025 Set-Aside Program supports affordable housing development and community investment initiatives across all eligible member institutions. Reservations are evaluated on project readiness, community impact, and compliance with federal guidelines.',
    CURRENT_DATE - INTERVAL '10 days',
    CURRENT_DATE + INTERVAL '60 days',
    5000000.00,
    1250000.00,
    'OPEN'
  ),
  (
    'FY 2024 Set-Aside Program',
    2024,
    'The FY 2024 Set-Aside Program has concluded. All reservations have been processed and final allocations disbursed. Please refer to the annual report for detailed outcomes and impact metrics.',
    '2024-01-15',
    '2024-06-30',
    4500000.00,
    4500000.00,
    'CLOSED'
  ),
  (
    'FY 2023 Set-Aside Program',
    2023,
    'The FY 2023 Set-Aside Program supported nine approved reservations across member institutions. Final disbursements were completed in Q3 2023.',
    '2023-01-10',
    '2023-07-15',
    3800000.00,
    3620000.00,
    'CLOSED'
  ),
  (
    'FY 2026 Set-Aside Program',
    2026,
    'The FY 2026 Set-Aside Program is scheduled to open in the next quarter. Program guidelines and eligibility criteria will be published prior to the opening date.',
    CURRENT_DATE + INTERVAL '90 days',
    CURRENT_DATE + INTERVAL '270 days',
    6000000.00,
    0.00,
    'UPCOMING'
  )
ON CONFLICT DO NOTHING;
