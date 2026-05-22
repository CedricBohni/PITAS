package ch.unisg.pitas.auctionhouse.adapter.out.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.adapter.common.clients.PitasMqttClient;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionHouseEventMqttDispatcher;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionHouseEventMqttListener;
import ch.unisg.pitas.common.ConfigProperties;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("mqtt")
@RequiredArgsConstructor
public class SubscribeToFeedMqttAdapter {

    private static final Logger LOGGER = LogManager.getLogger(SubscribeToFeedMqttAdapter.class);

    private final AuctionHouseEventMqttDispatcher dispatcher;

    private final ConfigProperties config;

    public void subscribeToFeed(String topic, AuctionHouseEventMqttListener auctionHouseEventMqttListener) {
        LOGGER.info("Subscribing to feed via MQTT: {}", topic);

        try {
            dispatcher.registerTopicAndListener(config.getMqttBaseTopic() + topic, auctionHouseEventMqttListener);

            PitasMqttClient mqttClient = PitasMqttClient.getInstance(config.getMqttBrokerAddress(), dispatcher);

            if (!mqttClient.isConnected()) {
                LOGGER.info("MQTT client is not connected. Attempting to connect.");
                mqttClient.connect();
            }

            LOGGER.debug("Subscribing to MQTT topic: {}", topic);
            mqttClient.subscribeToTopic(topic);

            LOGGER.info("Successfully subscribed to topic: {}", topic);

        } catch (Exception e) {
            LOGGER.error("Failed to subscribe to feed via MQTT: {}", topic, e);
        }
    }
}
