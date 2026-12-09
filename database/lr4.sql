BEGIN;

CREATE TABLE IF NOT EXISTS change_outbox (
    event_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    payload JSONB NOT NULL
);

CREATE TABLE IF NOT EXISTS change_log (
    event_id BIGINT PRIMARY KEY,
    occurred_at TIMESTAMPTZ NOT NULL,
    operation VARCHAR(6) NOT NULL CHECK (operation IN ('INSERT', 'UPDATE', 'DELETE')),
    entity_type VARCHAR(7) NOT NULL CHECK (entity_type IN ('Student', 'Tutor')),
    entity_id BIGINT NOT NULL,
    old_values JSONB,
    new_values JSONB,
    logged_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS change_mail_sent (
    event_id BIGINT PRIMARY KEY,
    sent_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE OR REPLACE FUNCTION queue_tutoring_change() RETURNS trigger
LANGUAGE plpgsql AS $$
DECLARE
    before_row jsonb;
    after_row jsonb;
    changed_id bigint;
BEGIN
    IF TG_OP = 'UPDATE' AND NEW IS NOT DISTINCT FROM OLD THEN
        RETURN NULL;
    END IF;
    IF TG_OP <> 'INSERT' THEN
        before_row := to_jsonb(OLD);
        changed_id := OLD.id;
    END IF;
    IF TG_OP <> 'DELETE' THEN
        after_row := to_jsonb(NEW);
        changed_id := NEW.id;
    END IF;

    INSERT INTO change_outbox(payload) VALUES (jsonb_build_object(
        'version', 1,
        'occurredAt', statement_timestamp(),
        'operation', TG_OP,
        'entityType', TG_ARGV[0],
        'entityId', changed_id,
        'oldValues', before_row,
        'newValues', after_row
    ));
    RETURN NULL;
END;
$$;

DROP TRIGGER IF EXISTS student_change_outbox ON students;
CREATE TRIGGER student_change_outbox
AFTER INSERT OR UPDATE OR DELETE ON students
FOR EACH ROW EXECUTE FUNCTION queue_tutoring_change('Student');

DROP TRIGGER IF EXISTS tutor_change_outbox ON tutors;
CREATE TRIGGER tutor_change_outbox
AFTER INSERT OR UPDATE OR DELETE ON tutors
FOR EACH ROW EXECUTE FUNCTION queue_tutoring_change('Tutor');

COMMIT;
