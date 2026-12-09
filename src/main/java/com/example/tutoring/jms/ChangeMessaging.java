package com.example.tutoring.jms;

import org.apache.activemq.artemis.api.core.QueueConfiguration;
import org.apache.activemq.artemis.api.core.RoutingType;
import org.apache.activemq.artemis.api.core.SimpleString;
import org.apache.activemq.artemis.core.config.CoreAddressConfiguration;
import org.apache.activemq.artemis.core.settings.impl.AddressSettings;
import org.springframework.boot.autoconfigure.jms.artemis.ArtemisConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration(proxyBeanMethods = false)
@EnableJms
@EnableScheduling
class ChangeMessaging {
    static final String TOPIC = "tutoring.changes";
    static final String AUDIT = "tutoring.audit";
    static final String MAIL = "tutoring.mail";
    static final String TYPE = "TutoringChange.v1";
    private static final String DEAD = "tutoring.dead";

    @Bean
    ArtemisConfigurationCustomizer changeDestinations() {
        return broker -> {
            broker.addAddressConfiguration(new CoreAddressConfiguration().setName(TOPIC)
                    .addRoutingType(RoutingType.MULTICAST)
                    .addQueueConfiguration(subscription(AUDIT))
                    .addQueueConfiguration(subscription(MAIL)));
            broker.addAddressConfiguration(new CoreAddressConfiguration().setName(DEAD)
                    .addRoutingType(RoutingType.ANYCAST)
                    .addQueueConfiguration(QueueConfiguration.of(DEAD)
                            .setRoutingType(RoutingType.ANYCAST).setDurable(true)));
            broker.addAddressSetting(TOPIC, new AddressSettings()
                    .setDeadLetterAddress(SimpleString.of(DEAD))
                    .setMaxDeliveryAttempts(5).setRedeliveryDelay(2000)
                    .setAutoCreateAddresses(false).setAutoCreateQueues(false));
        };
    }

    private QueueConfiguration subscription(String name) {
        return QueueConfiguration.of(name).setAddress(TOPIC)
                .setRoutingType(RoutingType.MULTICAST).setDurable(true);
    }
}
