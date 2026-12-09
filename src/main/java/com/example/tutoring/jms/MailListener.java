package com.example.tutoring.jms;

import jakarta.jms.JMSException;
import jakarta.jms.Message;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;

@Component
class MailListener {
    private final ChangeEventReader reader;
    private final JdbcTemplate database;
    private final JavaMailSender mail;
    private final String sender;
    private final String[] recipients;

    MailListener(ChangeEventReader reader, JdbcTemplate database, JavaMailSender mail,
                 @Value("${lab.mail.from}") String sender, @Value("${lab.mail.to}") String recipients) {
        this.reader = reader;
        this.database = database;
        this.mail = mail;
        this.sender = sender;
        this.recipients = Arrays.stream(recipients.split(",")).map(String::strip)
                .filter(address -> !address.isEmpty()).toArray(String[]::new);
    }

    @JmsListener(destination = ChangeMessaging.TOPIC + "::" + ChangeMessaging.MAIL, concurrency = "1")
    public void receive(Message message) throws JMSException, IOException {
        var event = reader.read(message);
        if (recipients.length == 0 || !event.entityType().equals("Student") || !event.operation().equals("INSERT")) {
            return;
        }
        if (Boolean.TRUE.equals(database.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM change_mail_sent WHERE event_id = ?)", Boolean.class, event.id()))) {
            return;
        }

        SimpleMailMessage notification = new SimpleMailMessage();
        notification.setFrom(sender);
        notification.setTo(recipients);
        notification.setSubject("Добавлен ученик №" + event.entityId());
        notification.setText("""
                Событие: %d
                Время: %s
                Имя: %s
                Класс: %d
                """.formatted(event.id(), event.occurredAt(), event.after().path("full_name").asText(),
                event.after().path("grade").intValue()));
        mail.send(notification);
        database.update("INSERT INTO change_mail_sent(event_id) VALUES (?) ON CONFLICT DO NOTHING", event.id());
    }
}
