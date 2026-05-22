package ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.ExecutedWorkerFromAuctionHouseEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.ExecutedWorkerFromAuctionHouseEventHandler;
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

@Component
@Profile("mqtt")
@RequiredArgsConstructor
public class AuctionHouseResultsEventListenerMqttAdapter implements AuctionHouseEventMqttListener {

    private static final Logger LOGGER = LogManager.getLogger(AuctionHouseResultsEventListenerMqttAdapter.class);

    private final ExecutedWorkerFromAuctionHouseEventHandler executedWorkerFromAuctionHouseEventHandler;

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public boolean handleEvent(String topic, MqttMessage message) {
        String payload = new String(message.getPayload());
        LOGGER.info("Received MQTT message on topic '{}': {}", topic, payload);

        try {

            JsonNode data = mapper.readTree(payload);
            String auctionId = data.get("auctionId").asText();
            String outputData = data.get("outputData").asText();

            ExecutedWorkerFromAuctionHouseEvent executedWorkerFromAuctionHouseEvent = new ExecutedWorkerFromAuctionHouseEvent(
                new AuctionedJob.OutputData(outputData),
                new Auction.AuctionId(auctionId)
            );

            executedWorkerFromAuctionHouseEventHandler.handleExecutedJobEvent(executedWorkerFromAuctionHouseEvent);
            LOGGER.info("Successfully processed auction results for auctionId '{}'", auctionId);

            return true;

        } catch (IllegalArgumentException e) {
            LOGGER.error("Invalid payload received on topic '{}': {}", topic, payload, e);
            return false;
        } catch (Exception e) {
            LOGGER.error("Failed to process MQTT message on topic '{}': {}", topic, payload, e);
            return false;
        }
    }
}
