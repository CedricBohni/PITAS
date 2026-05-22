package ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.BidJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.BidPlacedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.BidPlacedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.AuctionNotFoundError;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("mqtt")
@RequiredArgsConstructor
public class AuctionBidEventListenerMqttAdapter implements AuctionHouseEventMqttListener {
    private static final Logger LOGGER = LogManager.getLogger(AuctionBidEventListenerMqttAdapter.class);

    private final BidPlacedEventHandler bidPlacedEventHandler;

    @Override
    public boolean handleEvent(String topic, MqttMessage message) {
        LOGGER.info("Received new bid via MQTT. Topic: {}", topic);

        try {

            String payload = new String(message.getPayload());
            JsonNode data = new ObjectMapper().readTree(payload);

            String auctionId = extractAuctionIdFromTopic(topic);
            String bidderId = data.get("bidderId").asText();

            BidPlacedEvent event = new BidPlacedEvent(BidJsonRepresentation.deserialize(auctionId, bidderId));
            bidPlacedEventHandler.handleEvent(event);

            LOGGER.info("Bid successfully processed for auctionId: {}", auctionId);

        } catch (JsonProcessingException | AuctionNotFoundError e) {
            LOGGER.error("Failed to parse bid via MQTT", e);
            return false;
        }
        return true;
    }

    private String extractAuctionIdFromTopic(String topic) {
        String[] split = topic.split("/");
        return split[split.length - 2];
    }
}
