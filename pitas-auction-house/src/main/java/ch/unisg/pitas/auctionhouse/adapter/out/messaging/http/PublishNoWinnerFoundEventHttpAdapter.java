package ch.unisg.pitas.auctionhouse.adapter.out.messaging.http;

import ch.unisg.pitas.auctionhouse.application.port.out.auctions.NoWinnerFoundEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.NoWinnerFoundEventPort;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.fge.jackson.jsonpointer.JsonPointer;
import com.github.fge.jackson.jsonpointer.JsonPointerException;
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

@Component
@RequiredArgsConstructor
public class PublishNoWinnerFoundEventHttpAdapter implements NoWinnerFoundEventPort {

    private static final Logger LOGGER = LogManager.getLogger(PublishNoWinnerFoundEventHttpAdapter.class);

    private final ConfigProperties config;

    @Override
    public void publishNoWinnerFoundEvent(NoWinnerFoundEvent event) {

        LOGGER.info("Publishing No Winner Found event for Job ID: {}", event.jobId().value());

        try {
            JsonPatch jsonPatch = new JsonPatch(List.of(
                new ReplaceOperation(new JsonPointer("/schedulerStatus"), new TextNode("UNASSIGNED"))
            ));

            String requestBody = new ObjectMapper().writeValueAsString(jsonPatch);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(config.getSchedulerUri() + "/scheduler/" + event.jobId().value()))
                .header("Content-Type", "application/json-patch+json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            HttpClient client = HttpClient.newHttpClient();
            client.send(request, HttpResponse.BodyHandlers.ofString());

            LOGGER.info("Job unassigned sent successfully for Job ID: {}", event.jobId().value());

        } catch (JsonProcessingException | JsonPointerException e) {
            LOGGER.error("Failed to process JSON patch for Job ID: {}", event.jobId().value(), e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
