package ch.unisg.pitas.auctionhouse.adapter.out.web;

import ch.unisg.pitas.auctionhouse.application.port.out.bids.PlaceBidForAuctionPort;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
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

/**
 * This class is a template for implementing an HTTP adapter that places bid.
 * PUT request to /<auctionId>/bids: application
 * {
 * ""winCallback": "string "
 * }
 */
@Component
@RequiredArgsConstructor
@Profile({"directory-websub", "crawl-websub", "http"})
public class PlaceBidForAuctionHttpAdapter implements PlaceBidForAuctionPort {
    private static final Logger LOGGER = LogManager.getLogger(PlaceBidForAuctionHttpAdapter.class);

    private final ConfigProperties config;

    @Override
    public void placeBid(Auction.AuctionId auctionId, Auction.CallbackUri bidCallback) {
        String auctionIdValue = auctionId.value();
        URI bidCallbackUri = bidCallback.value();
        String winCallbackUri = config.getWebSubAuctionFeedEndpoint() + "/" + auctionIdValue + "/win";


        try {
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode jsonPost = mapper.createObjectNode();
            jsonPost.put("winCallback", winCallbackUri);

            var requestBody = new ObjectMapper().writeValueAsString(jsonPost);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(bidCallbackUri)
                .header("Content-Type", "application/bid+json")
                .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            LOGGER.info("Placing bid for auction ID: {} to callback URI: {}", auctionIdValue, bidCallbackUri);

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();
            if (statusCode >= 200 && statusCode < 300) {
                LOGGER.info("Successfully placed bid for auction ID: {}. Response Code: {}", auctionIdValue, statusCode);
            } else {
                LOGGER.error("Failed to place bid for auction ID: {}. Response Code: {}, Response Body: {}",
                    auctionIdValue, statusCode, response.body());
            }

        } catch (JsonProcessingException e) {
            LOGGER.error("Error creating JSON payload for auction ID: {}. Message: {}", auctionIdValue, e.getMessage(), e);
            throw new RuntimeException("Failed to create JSON payload for bid request.", e);
        } catch (IOException | InterruptedException e) {
            LOGGER.error("Error while sending bid request for auction ID: {}. Message: {}", auctionIdValue, e.getMessage(), e);
            throw new RuntimeException("Failed to send bid request.", e);
        } catch (Exception e) {
            LOGGER.error("Unexpected error during bid placement for auction ID: {}. Message: {}", auctionIdValue, e.getMessage(), e);
            throw new RuntimeException("Unexpected error during bid placement.", e);
        }
    }
}
