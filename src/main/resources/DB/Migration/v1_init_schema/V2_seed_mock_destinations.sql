-- V4__seed_mock_destination.sql
-- Data Layer.
-- Seeds one mock destination plus a source-register entry and a sample
-- FAQ, so the app has something to demo against even before
-- DataLoaderRunner ingests a team's real CSV.

INSERT INTO source_register (source_name, source_type, url, retrieved_date, is_mock, notes) VALUES
    ('Team-curated mock dataset', 'MOCK', NULL, CURRENT_DATE, TRUE,
     'Illustrative data prepared for the prototype — not an official or real-time source.');

INSERT INTO destination (name, state, description, seasonal_note, is_mock) VALUES
    ('Jaipur', 'Rajasthan',
     'The "Pink City", known for its forts, palaces and vibrant markets. Sample/mock destination for demo purposes.',
     'Best visited October to March; summers are extremely hot.', TRUE);

INSERT INTO faq_entry (destination_id, question, answer_text, source_id, is_mock)
SELECT d.id, 'What is the best time of year to visit Jaipur?',
       'Based on this prototype''s mock data, October through March is indicated as the most comfortable season, avoiding the peak summer heat. This is illustrative guidance only, not an official travel advisory.',
       sr.id, TRUE
FROM destination d, source_register sr
WHERE d.name = 'Jaipur' AND sr.source_name = 'Team-curated mock dataset';

INSERT INTO faq_entry (destination_id, question, answer_text, source_id, is_mock)
SELECT d.id, 'Is Jaipur suitable for a family trip with young children?',
       'This prototype''s mock data tags several attractions as family-friendly with documented accessibility notes; check each attraction''s accessibilityNotes field before finalizing a plan. This is illustrative guidance only.',
       sr.id, TRUE
FROM destination d, source_register sr
WHERE d.name = 'Jaipur' AND sr.source_name = 'Team-curated mock dataset';
