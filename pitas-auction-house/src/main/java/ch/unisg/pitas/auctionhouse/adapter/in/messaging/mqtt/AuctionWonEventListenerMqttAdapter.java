package ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionWonEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionWonEventHandler;
import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;
import ch.unisg.pitas.common.ConfigProperties;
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
public class AuctionWonEventListenerMqttAdapter implements AuctionHouseEventMqttListener {

    private static final Logger LOGGER = LogManager.getLogger(AuctionWonEventListenerMqttAdapter.class);
    private final ObjectMapper mapper = new ObjectMapper();

    private final AuctionWonEventHandler auctionWonEventHandler;
    private final ConfigProperties config;

    @Override
    public boolean handleEvent(String topic, MqttMessage message) {

        String payload = new String(message.getPayload());
        LOGGER.info("Received 'Auction Won' event via MQTT on topic '{}'", topic);

        try {
            JsonNode data = mapper.readTree(payload);

            AuctionedJob.JobId auctionId = new AuctionedJob.JobId(data.get("auctionId").asText());
            AuctionedJob.JobName jobName = new AuctionedJob.JobName(data.get("jobName").asText());
            AuctionedJob.JobType jobType = new AuctionedJob.JobType(data.get("jobType").asText());
            AuctionedJob.JobCredit credits = new AuctionedJob.JobCredit(data.get("credits").asInt());

            AuctionedJob.InputData inputData = data.hasNonNull("inputData")
                ? new AuctionedJob.InputData(data.get("inputData").asText())
                : null;

            String jobOrigin = config.getMqttBaseTopic() + data.get("auctionId").asText() + "/result";

            AuctionedJob job = new AuctionedJob(auctionId, jobName, jobType, credits, inputData);

            AuctionWonEvent event = new AuctionWonEvent(job, jobOrigin);
            auctionWonEventHandler.handleAuctionWonEvent(event);

            LOGGER.info("Successfully processed 'Auction Won' event for auctionId '{}'", auctionId.value());
            return true;

        } catch (IllegalArgumentException e) {
            LOGGER.error("Invalid payload for topic '{}': {}", topic, payload, e);
            return false;
        } catch (Exception e) {
            LOGGER.error("Error processing 'Auction Won' message on topic '{}': {}", topic, payload, e);
            return false;
        }
    }
}
