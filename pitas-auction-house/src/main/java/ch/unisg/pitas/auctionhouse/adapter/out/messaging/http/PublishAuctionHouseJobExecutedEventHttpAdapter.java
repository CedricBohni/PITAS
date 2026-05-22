package ch.unisg.pitas.auctionhouse.adapter.out.messaging.http;

import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionHouseOutputReceivedEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionHouseOutputReceivedPort;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.fge.jackson.jsonpointer.JsonPointer;
import com.github.fge.jackson.jsonpointer.JsonPointerException;
import com.github.fge.jsonpatch.AddOperation;
import com.github.fge.jsonpatch.JsonPatch;
import com.github.fge.jsonpatch.ReplaceOperation;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * This class send the outputData of the external Auctionhouse to our scheduler
 */
@Component
@RequiredArgsConstructor
public class PublishAuctionHouseJobExecutedEventHttpAdapter implements AuctionHouseOutputReceivedPort {
    private static final Logger LOGGER = LogManager.getLogger(PublishAuctionHouseJobExecutedEventHttpAdapter.class);

    private final ConfigProperties config;

    @Override
    public void sendOutputData(AuctionHouseOutputReceivedEvent event) {

        LOGGER.info("Sending outputData to scheduler");
        try {
            JsonPatch jsonPatch = new JsonPatch(List.of(
                new ReplaceOperation(new JsonPointer("/schedulerStatus"), new TextNode("EXECUTED")),
                new ReplaceOperation(new JsonPointer("/workerId"), new TextNode(event.auctionId().value())),
                new AddOperation(new JsonPointer("/outputData"), new TextNode(event.outputData().value()))));

            String requestBody = new ObjectMapper().writeValueAsString(jsonPatch);

            String endpoint = config.getSchedulerUri() + "/scheduler/" + event.auctionId().value();

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("Content-Type", "application/json-patch+json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            client.send(request, HttpResponse.BodyHandlers.ofString());

            LOGGER.info("Successfully sent outputData to scheduler at {}", endpoint);

        } catch (JsonProcessingException e) {
            LOGGER.error("Failed to process JSON for the patch request.", e);
            throw new RuntimeException("JSON processing failed while creating request payload.", e);
        } catch (IOException e) {
            LOGGER.error("I/O error occurred when sending HTTP request to endpoint: {}", config.getSchedulerUri(), e);
            throw new RuntimeException("I/O error during HTTP communication with the scheduler.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.error("HTTP request was interrupted while communicating with the scheduler endpoint.", e);
            throw new RuntimeException("HTTP request was interrupted.", e);
        } catch (JsonPointerException e) {
            LOGGER.error("Invalid JSON pointer syntax while constructing the patch request.", e);
            throw new RuntimeException("Invalid JSON pointer encountered while creating the request.", e);
        } catch (Exception e) {
            LOGGER.error("Unexpected error occurred while sending data to the scheduler.", e);
            throw new RuntimeException("An unexpected error occurred.", e);
        }
    }
}
