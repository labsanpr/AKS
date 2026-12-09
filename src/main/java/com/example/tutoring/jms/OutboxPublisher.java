package com.example.tutoring.jms;

import jakarta.jms.TextMessage;
import org.apache.activemq.artemis.jms.client.ActiveMQTopic;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class OutboxPublisher {
    private final JdbcTemplate database;
    private final JmsTemplate jms;

    OutboxPublisher(JdbcTemplate database, JmsTemplate jms) {
        this.database = database;
        this.jms = jms;
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void publish() {
        var pending = database.query("""
                SELECT event_id, (payload || jsonb_build_object('eventId', event_id))::text AS body
                FROM change_outbox ORDER BY event_id LIMIT 50 FOR UPDATE SKIP LOCKED
                """, (row, index) -> new Pending(row.getLong("event_id"), row.getString("body")));
        for (Pending event : pending) {
            jms.send(new ActiveMQTopic(ChangeMessaging.TOPIC), session -> {
                TextMessage message = session.createTextMessage(event.body());
                message.setJMSType(ChangeMessaging.TYPE);
                return message;
            });
            database.update("DELETE FROM change_outbox WHERE event_id = ?", event.id());
        }
    }

    private record Pending(long id, String body) {}
}
