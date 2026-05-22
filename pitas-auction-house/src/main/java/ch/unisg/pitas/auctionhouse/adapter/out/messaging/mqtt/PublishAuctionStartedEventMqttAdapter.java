package ch.unisg.pitas.auctionhouse.adapter.out.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.adapter.common.clients.PitasMqttClient;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionBidEventListenerMqttAdapter;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionHouseEventMqttDispatcher;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionStartedEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionStartedEventPort;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.HashMap;

/**
 * This class is a template for publishing auction started events via MQTT.
 */
@Component
@Profile("mqtt")
@RequiredArgsConstructor
public class PublishAuctionStartedEventMqttAdapter implements AuctionStartedEventPort {
    private static final Logger LOGGER = LogManager.getLogger(PublishAuctionStartedEventMqttAdapter.class);

    private final ConfigProperties config;
    private final AuctionHouseEventMqttDispatcher auctionEventsMqttDispatcher;

    private final AuctionBidEventListenerMqttAdapter auctionBidEventListenerMqttAdapter;

    private final SubscribeToFeedMqttAdapter subscribeToFeedMqttAdapter;

    @Override
    public void publishAuctionStartedEvent(AuctionStartedEvent event) {
        LOGGER.info("Publishing auction started event via MQTT");

        try {

            String topic = event.auction().getAuctionId().value() + "/bids";
            subscribeToFeedMqttAdapter.subscribeToFeed(topic, auctionBidEventListenerMqttAdapter);

            HashMap<String, String> values = new HashMap<>();
            values.put("auctionId", event.auction().getAuctionId().value());

            ObjectMapper objectMapper = new ObjectMapper();
            String payload = objectMapper.writeValueAsString(values);

            PitasMqttClient mqttClient = PitasMqttClient.getInstance(config.getMqttBrokerAddress(), auctionEventsMqttDispatcher);

            mqttClient.publish(config.getMqttBaseTopic() + event.auction().getJob().getJobType().value(), payload);

            LOGGER.info("Published auction started event via MQTT successfully.");

        } catch (Exception e) {
            LOGGER.error("Failed to publish auction started event via MQTT", e);
        }
    }
}
