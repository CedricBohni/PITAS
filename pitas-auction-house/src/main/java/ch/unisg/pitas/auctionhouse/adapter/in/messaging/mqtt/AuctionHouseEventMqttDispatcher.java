package ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.adapter.common.clients.PitasMqttClient;
import ch.unisg.pitas.common.ConfigProperties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Dispatches MQTT messages for known topics to associated event listeners. Used in conjunction with
 * {@link PitasMqttClient}.
 * <p>
 * This is where you can define MQTT topics and map them to event listeners, see
 * {@link AuctionHouseEventMqttDispatcher#initRouter()} and
 * {@link AuctionHouseEventMqttDispatcher#registerTopicAndListener(String, AuctionHouseEventMqttListener)}).
 * <p>
 * This class is only provided as an example to help you bootstrap the project. You are welcomed to
 * change or extend this class as you see fit.
 */
@Component
@Profile("mqtt")
public class AuctionHouseEventMqttDispatcher {

    private static final Logger LOGGER = LogManager.getLogger(AuctionHouseEventMqttDispatcher.class);

    private final Map<String, AuctionHouseEventMqttListener> router;
    private final AuctionStartedEventListenerMqttAdapter auctionStartedEventListenerMqttAdapter;
    private final AuctionWonEventListenerMqttAdapter auctionWonEventListenerMqttAdapter;
    private final ConfigProperties config;

    public AuctionHouseEventMqttDispatcher(
        @Lazy AuctionStartedEventListenerMqttAdapter auctionStartedEventListenerMqttAdapter,
        AuctionWonEventListenerMqttAdapter auctionWonEventListenerMqttAdapter,
        ConfigProperties configProperties
    ) {

        this.config = configProperties;
        this.router = new ConcurrentHashMap<>();
        this.auctionStartedEventListenerMqttAdapter = auctionStartedEventListenerMqttAdapter;
        this.auctionWonEventListenerMqttAdapter = auctionWonEventListenerMqttAdapter;

        initRouter();
    }

    public void registerTopicAndListener(String topic, AuctionHouseEventMqttListener listener) {
        if (topic == null || topic.isBlank()) {
            throw new IllegalArgumentException("Topic cannot be null or blank");
        }
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null");
        }
        router.put(topic, listener);
        LOGGER.info("Registered listener for topic: {}", topic);
    }

    private void initRouter() {
        String baseTopic = config.getMqttBaseTopic();
        String groupName = config.getGroupName();

        router.put(baseTopic + "adder", auctionStartedEventListenerMqttAdapter);
        router.put(baseTopic + "joker", auctionStartedEventListenerMqttAdapter);
        router.put(baseTopic + groupName + "/win", auctionWonEventListenerMqttAdapter);

        LOGGER.info("Initialized default router with topics: {}", router.keySet());

        PitasMqttClient mqttClient = PitasMqttClient.getInstance(config.getMqttBrokerAddress(), this);
        try {
            if (!mqttClient.isConnected()) {
                LOGGER.info("MQTT client is not connected. Attempting to connect.");
                mqttClient.connect();
            }
        } catch (Exception e) {
            LOGGER.error("Something went wrong will connecting to MQTT");
        }
    }

    /**
     * Returns all topics registered with this dispatcher.
     *
     * @return the set of registered topics
     */
    public Set<String> getAllTopics() {
        return router.keySet();
    }

    /**
     * Dispatches an event received via MQTT for a given topic.
     *
     * @param topic   the topic for which the MQTT message was received
     * @param message the received MQTT message
     */
    public void dispatchEvent(String topic, MqttMessage message) {
        AuctionHouseEventMqttListener listener = router.get(topic);

        if (listener != null) {
            LOGGER.debug("Dispatching event for topic: {}", topic);
            listener.handleEvent(topic, message);
        } else {
            LOGGER.warn("No listener registered for topic: {}", topic);
        }
    }
}
