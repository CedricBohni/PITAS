package ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionLaunchedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionLaunchedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Listener that handles auction started. This class is only provided as a template.
 */
@Component
@Profile("mqtt")
@RequiredArgsConstructor
public class AuctionStartedEventListenerMqttAdapter implements AuctionHouseEventMqttListener {

    private static final Logger LOGGER = LogManager.getLogger(AuctionStartedEventListenerMqttAdapter.class);
    private final ObjectMapper mapper = new ObjectMapper();

    private final AuctionLaunchedEventHandler auctionLaunchedEventHandler;

    @Override
    public boolean handleEvent(String topic, MqttMessage message) {

        String payload = new String(message.getPayload());
        LOGGER.info("Received 'Auction Started' message on topic '{}': {}", topic, payload);

        try {
            JsonNode data = mapper.readTree(payload);

            if (!data.hasNonNull("auctionId")) {
                throw new IllegalArgumentException("Payload is missing required field: auctionId");
            }

            String auctionId = data.get("auctionId").asText();
            String jobType = extractJobTypeFromTopic(topic);

            AuctionLaunchedEvent event = new AuctionLaunchedEvent(
                new AuctionedJob.JobType(jobType),
                null,
                new Auction.AuctionId(auctionId)
            );

            auctionLaunchedEventHandler.handleEvent(event);

            LOGGER.info("Successfully handled 'Auction Started' event for auctionId '{}'", auctionId);
            return true;

        } catch (IllegalArgumentException e) {
            LOGGER.error("Invalid payload for topic '{}': {}", topic, payload, e);
            return false;
        } catch (Exception e) {
            LOGGER.error("Error processing 'Auction Started' message on topic '{}': {}", topic, payload, e);
            return false;
        }
    }

    private String extractJobTypeFromTopic(String topic) {
        String[] topicParts = topic.split("/");
        if (topicParts.length < 2) {
            throw new IllegalArgumentException("Invalid topic format: " + topic);
        }
        return topicParts[1];
    }
}
