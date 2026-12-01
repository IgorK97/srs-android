-- Начальные данные справочников (выполняется один раз при создании БД, см. SeedCallback).
-- ВАЖНО: значения id должны совпадать с константами в data/db/Lookups.kt.
-- Правила файла: по одному оператору, оператор заканчивается «;», внутри строк «;» нет.

INSERT INTO deck_types(deck_type_id, name) VALUES (1, 'REGULAR'), (2, 'LANGUAGE');

INSERT INTO note_types(note_type_id, name) VALUES (1, 'Basic'), (2, 'Language');

INSERT INTO fields(note_type_id, ordinal, name) VALUES
    (1, 0, 'Front'), (1, 1, 'Back'),
    (2, 0, 'Front'), (2, 1, 'Back'), (2, 2, 'IPA');

INSERT INTO statuses(status_id, name) VALUES
    (1, 'NEW'), (2, 'LEARNING'), (3, 'REVIEW'), (4, 'RELEARNING');

INSERT INTO queues(queue_id, name) VALUES
    (1, 'NEW'), (2, 'LEARNING'), (3, 'REVIEW'), (4, 'DAY_LEARNING'), (5, 'SUSPENDED'), (6, 'BURIED');

INSERT INTO review_types(review_type_id, name) VALUES
    (1, 'LEARN'), (2, 'REVIEW'), (3, 'RELEARN'), (4, 'MANUAL');

INSERT INTO answer_types(answer_type_id, name) VALUES
    (1, 'AGAIN'), (2, 'HARD'), (3, 'GOOD'), (4, 'EASY');

INSERT INTO blob_states(blob_state_id, name) VALUES
    (1, 'LOCAL'), (2, 'SYNCED'), (3, 'REMOTE_ONLY');

INSERT INTO entity_types(entity_type_id, name) VALUES
    (1, 'NOTE'), (2, 'CARD'), (3, 'DECK'), (4, 'TAG'), (5, 'MEDIA');

INSERT INTO collection(id, usn, created, modified, schema_changed, last_sync_at, schema_version, configuration)
VALUES (1, 0,
        CAST(strftime('%s','now') AS INTEGER) * 1000,
        CAST(strftime('%s','now') AS INTEGER) * 1000,
        CAST(strftime('%s','now') AS INTEGER) * 1000,
        NULL, 1, '{}');
