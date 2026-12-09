package com.example.tutoring.jms;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Set;

@Component
class ChangeEventReader {
    private final ObjectMapper json;

    ChangeEventReader(ObjectMapper json) {
        this.json = json;
    }

    Event read(Message message) throws JMSException, IOException {
        if (!(message instanceof TextMessage text) || !ChangeMessaging.TYPE.equals(message.getJMSType())) {
            throw new IllegalArgumentException("Expected a TutoringChange.v1 TextMessage");
        }
        JsonNode root = json.reader().with(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .readTree(text.getText());
        require(root != null && root.isObject() && root.path("version").isIntegralNumber()
                && root.path("version").asText().equals("1"), "version");
        long eventId = id(root.path("eventId"));
        long entityId = id(root.path("entityId"));
        String operation = root.path("operation").asText();
        String entity = root.path("entityType").asText();
        require(Set.of("INSERT", "UPDATE", "DELETE").contains(operation), "operation");
        require(Set.of("Student", "Tutor").contains(entity), "entityType");
        OffsetDateTime occurredAt = OffsetDateTime.parse(root.path("occurredAt").asText());
        JsonNode before = snapshot(root.path("oldValues"), operation.equals("INSERT"), entity, entityId);
        JsonNode after = snapshot(root.path("newValues"), operation.equals("DELETE"), entity, entityId);
        return new Event(eventId, occurredAt, operation, entity, entityId, before, after);
    }

    private JsonNode snapshot(JsonNode row, boolean absent, String entity, long entityId) {
        if (absent) {
            require(row.isNull(), "null snapshot");
            return null;
        }
        require(row.isObject() && id(row.path("id")) == entityId && row.path("full_name").isTextual(), "snapshot");
        if (entity.equals("Student")) {
            JsonNode tutor = row.path("tutor_id");
            JsonNode exam = row.path("target_exam");
            require(row.path("grade").isIntegralNumber() && (exam.isNull() || exam.isTextual()), "student snapshot");
            if (!tutor.isNull()) {
                id(tutor);
            }
        } else {
            require(row.path("subject").isTextual() && row.path("hourly_rate").isNumber()
                    && row.path("experience_years").isIntegralNumber(), "tutor snapshot");
        }
        return row;
    }

    private long id(JsonNode value) {
        require(value.isIntegralNumber() && value.canConvertToLong() && value.longValue() > 0, "positive ID");
        return value.longValue();
    }

    private void require(boolean valid, String field) {
        if (!valid) {
            throw new IllegalArgumentException("Invalid change event: " + field);
        }
    }

    record Event(long id, OffsetDateTime occurredAt, String operation, String entityType,
                 long entityId, JsonNode before, JsonNode after) {}
}
