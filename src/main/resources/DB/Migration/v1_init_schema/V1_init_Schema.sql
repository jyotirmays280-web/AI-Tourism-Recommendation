-- V1__init_schema.sql
-- Data Layer: initial schema for all entities in com.tourism.planner.entity.
-- PostgreSQL syntax (BIGSERIAL / GENERATED identity, TIMESTAMP, no ENGINE clause).

CREATE TABLE destination (
                             id              BIGSERIAL PRIMARY KEY,
                             name            VARCHAR(150) NOT NULL,
                             state           VARCHAR(100),
                             description     VARCHAR(2000),
                             seasonal_note   VARCHAR(500),
                             is_mock         BOOLEAN NOT NULL DEFAULT TRUE,
                             CONSTRAINT uq_destination_name UNIQUE (name)
);

CREATE TABLE category (
                          id           BIGSERIAL PRIMARY KEY,
                          name         VARCHAR(80) NOT NULL,
                          description  VARCHAR(500),
                          CONSTRAINT uq_category_name UNIQUE (name)
);

CREATE TABLE interest (
                          id           BIGSERIAL PRIMARY KEY,
                          name         VARCHAR(80) NOT NULL,
                          description  VARCHAR(500),
                          CONSTRAINT uq_interest_name UNIQUE (name)
);

CREATE TABLE source_register (
                                 id              BIGSERIAL PRIMARY KEY,
                                 source_name     VARCHAR(200) NOT NULL,
                                 source_type     VARCHAR(60),
                                 url             VARCHAR(500),
                                 retrieved_date  DATE,
                                 is_mock         BOOLEAN NOT NULL DEFAULT TRUE,
                                 notes           VARCHAR(500)
);

CREATE TABLE facility (
                          id              BIGSERIAL PRIMARY KEY,
                          destination_id  BIGINT NOT NULL REFERENCES destination(id),
                          attraction_id   BIGINT,
                          name            VARCHAR(150) NOT NULL,
                          facility_type   VARCHAR(60),
                          notes           VARCHAR(500),
                          is_mock         BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE faq_entry (
                           id              BIGSERIAL PRIMARY KEY,
                           destination_id  BIGINT NOT NULL REFERENCES destination(id),
                           question        VARCHAR(500) NOT NULL,
                           answer_text     TEXT NOT NULL,
                           source_id       BIGINT REFERENCES source_register(id),
                           is_mock         BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE attraction (
                            id                             BIGSERIAL PRIMARY KEY,
                            destination_id                 BIGINT NOT NULL REFERENCES destination(id),
                            name                           VARCHAR(200) NOT NULL,
                            category                       VARCHAR(80),
                            description                    TEXT,
                            indicative_duration_minutes    INT,
                            accessibility_notes            VARCHAR(1000),
                            seasonal_notes                 VARCHAR(500),
                            latitude                       DOUBLE PRECISION,
                            longitude                      DOUBLE PRECISION,
                            transport_hints                VARCHAR(1000),
                            family_friendly                BOOLEAN,
                            source_id                      BIGINT REFERENCES source_register(id),
                            is_mock                        BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_attraction_destination ON attraction(destination_id);
CREATE INDEX idx_attraction_category ON attraction(category);

-- @ElementCollection tables (List<String> fields on Attraction/TripPreference/ItineraryItem)
CREATE TABLE attraction_interest_tags (
                                          attraction_id  BIGINT NOT NULL REFERENCES attraction(id),
                                          interest_tag   VARCHAR(80)
);

CREATE TABLE trip_preference (
                                 id                    BIGSERIAL PRIMARY KEY,
                                 destination           VARCHAR(150) NOT NULL,
                                 day_count             INT NOT NULL,
                                 budget_band           VARCHAR(20),
                                 traveller_type        VARCHAR(30),
                                 language_preference   VARCHAR(20),
                                 created_at            TIMESTAMP NOT NULL
);

CREATE TABLE trip_preference_interests (
                                           trip_preference_id  BIGINT NOT NULL REFERENCES trip_preference(id),
                                           interest             VARCHAR(80)
);

CREATE TABLE trip_preference_mobility_needs (
                                                trip_preference_id  BIGINT NOT NULL REFERENCES trip_preference(id),
                                                mobility_need        VARCHAR(60)
);

CREATE TABLE itinerary_plan (
                                id                    BIGSERIAL PRIMARY KEY,
                                trip_preference_id    BIGINT NOT NULL REFERENCES trip_preference(id),
                                destination           VARCHAR(150) NOT NULL,
                                contains_mock_data    BOOLEAN NOT NULL DEFAULT TRUE,
                                created_at            TIMESTAMP NOT NULL
);

CREATE TABLE itinerary_day (
                               id                       BIGSERIAL PRIMARY KEY,
                               itinerary_plan_id        BIGINT NOT NULL REFERENCES itinerary_plan(id),
                               day_number               INT NOT NULL,
                               estimated_total_minutes  INT
);

CREATE TABLE itinerary_item (
                                id                          BIGSERIAL PRIMARY KEY,
                                itinerary_day_id            BIGINT NOT NULL REFERENCES itinerary_day(id),
                                attraction_id                BIGINT NOT NULL REFERENCES attraction(id),
                                order_index                  INT NOT NULL,
                                reason_for_recommendation    VARCHAR(500),
                                is_mock                      BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE itinerary_item_source_ids (
                                           itinerary_item_id  BIGINT NOT NULL REFERENCES itinerary_item(id),
                                           source_id           VARCHAR(60)
);

CREATE TABLE feedback_log (
                              id                    BIGSERIAL PRIMARY KEY,
                              trip_preference_id    BIGINT REFERENCES trip_preference(id),
                              rating                INT NOT NULL,
                              category              VARCHAR(40) NOT NULL,
                              comments              VARCHAR(1000),
                              created_at            TIMESTAMP NOT NULL
);

CREATE TABLE document_chunk (
                                id                BIGSERIAL PRIMARY KEY,
                                destination_id     BIGINT NOT NULL REFERENCES destination(id),
                                category            VARCHAR(80),
                                source_id           BIGINT REFERENCES source_register(id),
                                chunk_text          TEXT NOT NULL,
                                chunk_index         INT,
                                token_count         INT,
                                vector_store_id     VARCHAR(100),
                                is_mock             BOOLEAN NOT NULL DEFAULT TRUE,
                                created_at          TIMESTAMP NOT NULL
);

CREATE INDEX idx_chunk_destination ON document_chunk(destination_id);
CREATE INDEX idx_chunk_vector_store_id ON document_chunk(vector_store_id);

-- NOTE: the actual embedding vectors live in a separate table
-- ("document_chunk_embedding" by default), created and managed by Spring
-- AI's PgVectorStore itself (initialize-schema: true in application.yml)
-- once the pgvector extension is enabled in V3 — not created here, since
-- its schema is owned by the PgVectorStore library, not this project.
