package ch.unisg.pitas.auctionhouse.adapter.out.messaging.http;

import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionStartedEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionStartedEventPort;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;

/**
 * Adapter to inform an external auction house about new auction
 * This class is only used in plain http, as soon as websub or mqtt is activated this class is not needed and has to be
 * out commented
 */

@Component
@RequiredArgsConstructor
@Profile({"http"})
public class AuctionPublishedEventHttpAdapter implements AuctionStartedEventPort {
    private static final Logger LOGGER = LogManager.getLogger(AuctionPublishedEventHttpAdapter.class);

    private final ConfigProperties config;

    @Override
    public void publishAuctionStartedEvent(AuctionStartedEvent event) {

        LOGGER.info("Publishing auction started event for Auction ID: {}", event.auction().getAuctionId().value());

        try {

            HashMap<String, String> values = new HashMap<>();
            values.put("auctionId", event.auction().getAuctionId().value());
            values.put("bidCallback", config.getAuctionHouseUri() + "/auctions/" + event.auction().getAuctionId().value() + "/bids");

            ObjectMapper objectMapper = new ObjectMapper();
            String requestBody = objectMapper.writeValueAsString(values);


            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(config.getAuctionHouseUri() + "/auctions/" + event.auction().getJob().getJobType().value()))
                .header("Content-Type", "application/new-auction+json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 400) {
                throw new IOException("HTTP error: " + response.statusCode());
            }
            LOGGER.info("Auction started event successfully published for Auction ID: {}", event.auction().getAuctionId().value());

        } catch (JsonProcessingException e) {
            LOGGER.error("Failed to serialize auction started event payload for Auction ID: {}", event.auction().getAuctionId().value(), e);
            throw new IllegalStateException("Failed to serialize event payload", e);
        } catch (IOException | InterruptedException e) {
            LOGGER.error("Failed to send auction started event for Auction ID: {}", event.auction().getAuctionId().value(), e);
            throw new IllegalStateException("Failed to send auction started event", e);
        }
    }
}
