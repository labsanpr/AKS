package com.example.tutoring.jms;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
class AuditListener {
    private final ChangeEventReader reader;
    private final JdbcTemplate database;

    AuditListener(ChangeEventReader reader, JdbcTemplate database) {
        this.reader = reader;
        this.database = database;
    }

    @JmsListener(destination = ChangeMessaging.TOPIC + "::" + ChangeMessaging.AUDIT)
    public void receive(Message message) throws JMSException, IOException {
        var event = reader.read(message);
        database.update("""
                INSERT INTO change_log(event_id, occurred_at, operation, entity_type, entity_id, old_values, new_values)
                VALUES (?, ?, ?, ?, ?, CAST(? AS jsonb), CAST(? AS jsonb))
                ON CONFLICT (event_id) DO NOTHING
                """, event.id(), event.occurredAt(), event.operation(), event.entityType(), event.entityId(),
                snapshot(event.before()), snapshot(event.after()));
    }

    private String snapshot(JsonNode node) {
        return node == null ? null : node.toString();
    }
}
