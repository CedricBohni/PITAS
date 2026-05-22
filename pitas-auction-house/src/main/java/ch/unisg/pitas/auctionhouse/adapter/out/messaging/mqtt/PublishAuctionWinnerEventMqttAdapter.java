package ch.unisg.pitas.auctionhouse.adapter.out.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.adapter.common.clients.PitasMqttClient;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionHouseEventMqttDispatcher;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionHouseResultsEventListenerMqttAdapter;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionWinnerFoundEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionWinnerFoundEventPort;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.HashMap;

/**
 * This class is a template for sending auction won events via MQTT. This class was created here only
 * as a placeholder, it is up to you to decide how such events should be sent.
 */
@Component
@Profile("mqtt")
@RequiredArgsConstructor
public class PublishAuctionWinnerEventMqttAdapter implements AuctionWinnerFoundEventPort {
    private static final Logger LOGGER = LogManager.getLogger(PublishAuctionWinnerEventMqttAdapter.class);

    private final ConfigProperties config;

    private final AuctionHouseEventMqttDispatcher auctionEventsMqttDispatcher;

    private final AuctionHouseResultsEventListenerMqttAdapter auctionHouseResultsEventListenerMqttAdapter;

    private final SubscribeToFeedMqttAdapter subscribeToFeedMqttAdapter;

    @Override
    public void publishAuctionWinnerFoundEvent(AuctionWinnerFoundEvent event) {
        LOGGER.info("Publishing auction won event via MQTT");

        try {
            String topic = event.auction().getAuctionId().value() + "/result";
            subscribeToFeedMqttAdapter.subscribeToFeed(topic, auctionHouseResultsEventListenerMqttAdapter);

            PitasMqttClient mqttClient = PitasMqttClient.getInstance(config.getMqttBrokerAddress(), auctionEventsMqttDispatcher);

            String requestBody = getRequestBody(event);

            String mqttTopic = config.getMqttBaseTopic() + event.winningBid().getWinCallbackUri().value() + "/win";
            mqttClient.publish(mqttTopic, requestBody);

            LOGGER.info("Successfully published auction won event to MQTT topic: {}", mqttTopic);

        } catch (JsonProcessingException e) {
            LOGGER.error("Failed to serialize payload into JSON", e);
        } catch (MqttException e) {
            LOGGER.error("Failed to publish auction won event via MQTT", e);
        } catch (Exception e) {
            LOGGER.error("Error publishing auction winner found event via MQTT", e);
        }

    }

    private String getRequestBody(AuctionWinnerFoundEvent event) throws JsonProcessingException {
        HashMap<String, Object> values = new HashMap<>() {{
            put("auctionId", event.auction().getAuctionId().value());
            put("jobName", event.auction().getJob().getJobName().value());
            put("jobType", event.auction().getJob().getJobType().value());
            if (event.auction().getJob().getInputData() != null) {
                put("inputData", event.auction().getJob().getInputData().value());
            }
            put("credits", event.auction().getJob().getCredits().value());
            put("jobOrigin", config.getGroupName());
        }};

        try {
            String requestBody = new ObjectMapper().writeValueAsString(values);
            LOGGER.debug("Built request body: {}", requestBody);
            return requestBody;
        } catch (JsonProcessingException e) {
            LOGGER.error("Failed to serialize payload into JSON", e);
            throw new RuntimeException("JSON Serialization error", e);
        }
    }
}
