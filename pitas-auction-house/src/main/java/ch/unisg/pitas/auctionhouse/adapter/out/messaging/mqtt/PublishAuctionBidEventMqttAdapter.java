package ch.unisg.pitas.auctionhouse.adapter.out.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.adapter.common.clients.PitasMqttClient;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionHouseEventMqttDispatcher;
import ch.unisg.pitas.auctionhouse.application.port.out.bids.PlaceBidForAuctionPort;
import ch.unisg.pitas.auctionhouse.domain.Auction;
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
 * This class is a template for implementing an MQTT adapter that places bid.
 */
@Component
@Profile("mqtt")
@RequiredArgsConstructor
public class PublishAuctionBidEventMqttAdapter implements PlaceBidForAuctionPort {
    private static final Logger LOGGER = LogManager.getLogger(PublishAuctionBidEventMqttAdapter.class);

    private final ConfigProperties config;

    private final AuctionHouseEventMqttDispatcher auctionEventsMqttDispatcher;


    @Override
    public void placeBid(Auction.AuctionId auctionId, Auction.CallbackUri bidCallback) {
        String auctionIdValue = auctionId.value();
        String topic = config.getMqttBaseTopic() + auctionIdValue + "/bids";


        LOGGER.info("Preparing to publish auction bid event for Auction ID: {} via MQTT to topic: {}", auctionIdValue, topic);

        PitasMqttClient mqttClient = PitasMqttClient.getInstance(config.getMqttBrokerAddress(), auctionEventsMqttDispatcher);

        HashMap<String, String> values = new HashMap<>() {{
            put("bidderId", config.getGroupName());
        }};

        try {
            var objectMapper = new ObjectMapper();
            String payload = objectMapper.writeValueAsString(values);

            mqttClient.publish(config.getMqttBaseTopic() + auctionId.value() + "/bids", payload);
            LOGGER.info("Successfully published bid event for Auction ID: {} to topic: {}", auctionIdValue, topic);

        } catch (JsonProcessingException e) {
            LOGGER.error("Error serializing bid details for Auction ID: {}. Message: {}", auctionIdValue, e.getMessage(), e);
            throw new RuntimeException("Failed to serialize bid details.", e);
        } catch (MqttException e) {
            LOGGER.error("Failed to publish bid event for Auction ID: {} to topic: {}. Message: {}", auctionIdValue, topic, e.getMessage(), e);
            throw new RuntimeException("Failed to publish bid event via MQTT.", e);
        }
    }
}
