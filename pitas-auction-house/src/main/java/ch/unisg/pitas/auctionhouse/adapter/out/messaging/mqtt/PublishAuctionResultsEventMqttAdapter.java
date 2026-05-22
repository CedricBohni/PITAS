package ch.unisg.pitas.auctionhouse.adapter.out.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.adapter.common.clients.PitasMqttClient;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionHouseEventMqttDispatcher;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.SchedulerOutputReceivedEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.SchedulerOutputReceivedPort;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * This class is a template for publishing auction started events via MQTT.
 */
@Component
@Profile("mqtt")
@RequiredArgsConstructor
public class PublishAuctionResultsEventMqttAdapter implements SchedulerOutputReceivedPort {
    private static final Logger LOGGER = LogManager.getLogger(PublishAuctionResultsEventMqttAdapter.class);

    // You can use this object to retrieve properties from application.properties, e.g. the
    // WebSub hub publish endpoint, etc.
    private final ConfigProperties config;
    private final AuctionHouseEventMqttDispatcher auctionEventsMqttDispatcher;

    @Override
    public void sendOutputData(SchedulerOutputReceivedEvent event) {

        PitasMqttClient mqttClient = PitasMqttClient.getInstance(config.getMqttBrokerAddress(),
            auctionEventsMqttDispatcher);

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode jsonPost = mapper.createObjectNode();
        jsonPost.put("auctionId", event.auctionId().value());
        jsonPost.put("outputData", event.outputData().value());

        try {
            String requestBody = new ObjectMapper().writeValueAsString(jsonPost);
            String topic = event.resultCallback().value().toASCIIString();
            mqttClient.publish(topic, requestBody);
            LOGGER.info("Publishing auction results: {} event via MQTT for topic: {}", event.outputData().value(), topic);
        } catch (JsonProcessingException e) {
            LOGGER.error(e.getMessage(), e);
            throw new RuntimeException(e);
        } catch (MqttException e) {
            System.err.println("Failed to publish auction results event via MQTT");
            throw new RuntimeException(e);
        }
    }
}
