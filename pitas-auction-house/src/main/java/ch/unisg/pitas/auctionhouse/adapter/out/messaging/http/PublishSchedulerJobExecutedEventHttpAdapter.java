package ch.unisg.pitas.auctionhouse.adapter.out.messaging.http;

import ch.unisg.pitas.auctionhouse.application.port.out.auctions.SchedulerOutputReceivedEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.SchedulerOutputReceivedPort;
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
 * This class send the outputData of our worker to the external auction house
 */
@Component
@RequiredArgsConstructor
@Profile({"directory-websub", "crawl-websub", "http"})
public class PublishSchedulerJobExecutedEventHttpAdapter implements SchedulerOutputReceivedPort {
    private static final Logger LOGGER = LogManager.getLogger(PublishSchedulerJobExecutedEventHttpAdapter.class);

    @Override
    public void sendOutputData(SchedulerOutputReceivedEvent event) {
        LOGGER.info("Sending Output to AuctionHouse");

        String auctionId = extractAuctionId(event.resultCallback().value());

        try {
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode jsonPost = mapper.createObjectNode();
            jsonPost.put("auctionId", auctionId);
            jsonPost.put("outputData", event.outputData().value());

            String requestBody = mapper.writeValueAsString(jsonPost);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(event.resultCallback().value())
                .header("Content-Type", "application/job-result+json")
                .method("POST", HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            HttpClient client = HttpClient.newHttpClient();
            client.send(request, HttpResponse.BodyHandlers.ofString());

            LOGGER.info("Successfully sent output data for auctionId: {} to URI: {}", auctionId, event.resultCallback().value());

        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.error("Failed to send outputData for auctionId: {} to URI: {}", auctionId, event.resultCallback().value(), e);
            throw new RuntimeException("Error during HTTP request or processing.", e);
        }

    }

    private String extractAuctionId(URI callbackUri) {
        String[] splitUri = callbackUri.toString().split("/");
        return splitUri[splitUri.length - 2];
    }
}
