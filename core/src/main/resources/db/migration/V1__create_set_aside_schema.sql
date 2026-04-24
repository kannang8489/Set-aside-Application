-- =============================================================================
-- V1__create_set_aside_schema.sql
--
-- Initial schema for the Set-Aside Application.
-- Managed by Flyway; do NOT modify this file after it has been applied.
-- To alter the schema, create a new versioned migration (V2__...).
-- =============================================================================

-- ---------------------------------------------------------------------------
-- Sequences
-- ---------------------------------------------------------------------------

CREATE SEQUENCE IF NOT EXISTS set_aside_applications_id_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE SEQUENCE IF NOT EXISTS set_aside_allocations_id_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- ---------------------------------------------------------------------------
-- set_aside_applications
-- ---------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS set_aside_applications (
    id                   BIGINT        NOT NULL DEFAULT nextval('set_aside_applications_id_seq'),
    member_id            VARCHAR(50)   NOT NULL,
    institution_name     VARCHAR(255)  NOT NULL,
    total_amount         NUMERIC(19,2) NOT NULL,
    set_aside_percentage NUMERIC(7,4)  NOT NULL
                             CONSTRAINT chk_set_aside_pct CHECK (set_aside_percentage BETWEEN 0 AND 100),
    fiscal_year          INTEGER       NOT NULL,
    submission_date      DATE,
    status               VARCHAR(20)   NOT NULL DEFAULT 'DRAFT'
                             CONSTRAINT chk_app_status
                             CHECK (status IN ('DRAFT','SUBMITTED','UNDER_REVIEW','APPROVED','REJECTED','WITHDRAWN')),
    notes                TEXT,
    created_at           TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by           VARCHAR(50)              NOT NULL DEFAULT 'system',
    updated_at           TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_by           VARCHAR(50)              NOT NULL DEFAULT 'system',

    CONSTRAINT pk_set_aside_applications PRIMARY KEY (id)
);

COMMENT ON TABLE  set_aside_applications                   IS 'Set-aside funding applications submitted by member institutions.';
COMMENT ON COLUMN set_aside_applications.member_id         IS 'ABA routing number or internal member identifier of the applicant.';
COMMENT ON COLUMN set_aside_applications.total_amount      IS 'Total monetary amount requested for set-aside in USD.';
COMMENT ON COLUMN set_aside_applications.set_aside_percentage IS 'Requested set-aside percentage (0.0000 – 100.0000).';
COMMENT ON COLUMN set_aside_applications.fiscal_year       IS 'Four-digit fiscal year to which this application applies.';
COMMENT ON COLUMN set_aside_applications.status            IS 'Lifecycle status: DRAFT → SUBMITTED → UNDER_REVIEW → APPROVED|REJECTED.';

-- Index: member look-ups and fiscal-year queries are the primary access paths.
CREATE INDEX IF NOT EXISTS idx_set_aside_app_member_id
    ON set_aside_applications (member_id);

CREATE INDEX IF NOT EXISTS idx_set_aside_app_fiscal_year
    ON set_aside_applications (fiscal_year);

CREATE INDEX IF NOT EXISTS idx_set_aside_app_status
    ON set_aside_applications (status);

CREATE INDEX IF NOT EXISTS idx_set_aside_app_member_fiscal
    ON set_aside_applications (member_id, fiscal_year);

-- ---------------------------------------------------------------------------
-- set_aside_allocations
-- ---------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS set_aside_allocations (
    id                    BIGINT        NOT NULL DEFAULT nextval('set_aside_allocations_id_seq'),
    application_id        BIGINT        NOT NULL,
    programme_code        VARCHAR(50)   NOT NULL,
    programme_name        VARCHAR(255)  NOT NULL,
    allocated_amount      NUMERIC(19,2) NOT NULL,
    allocation_percentage NUMERIC(7,4)  NOT NULL
                              CONSTRAINT chk_alloc_pct CHECK (allocation_percentage BETWEEN 0 AND 100),
    description           TEXT,
    created_at            TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by            VARCHAR(50)              NOT NULL DEFAULT 'system',
    updated_at            TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_by            VARCHAR(50)              NOT NULL DEFAULT 'system',

    CONSTRAINT pk_set_aside_allocations   PRIMARY KEY (id),
    CONSTRAINT fk_allocation_application  FOREIGN KEY (application_id)
        REFERENCES set_aside_applications (id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

COMMENT ON TABLE  set_aside_allocations                        IS 'Line-item allocations distributing a set-aside application amount across programmes.';
COMMENT ON COLUMN set_aside_allocations.application_id        IS 'Foreign key to the parent set_aside_applications row.';
COMMENT ON COLUMN set_aside_allocations.programme_code        IS 'Short code identifying the programme (e.g. AHP, CIP, EDGE).';
COMMENT ON COLUMN set_aside_allocations.allocated_amount      IS 'Monetary amount allocated to this programme in USD.';
COMMENT ON COLUMN set_aside_allocations.allocation_percentage IS 'Percentage of the parent application total represented by this allocation.';

-- Index: most allocation queries filter by parent application.
CREATE INDEX IF NOT EXISTS idx_set_aside_alloc_application_id
    ON set_aside_allocations (application_id);

CREATE INDEX IF NOT EXISTS idx_set_aside_alloc_programme_code
    ON set_aside_allocations (programme_code);
