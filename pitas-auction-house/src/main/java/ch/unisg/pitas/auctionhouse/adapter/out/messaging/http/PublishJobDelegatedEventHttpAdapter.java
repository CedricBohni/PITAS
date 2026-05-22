package ch.unisg.pitas.auctionhouse.adapter.out.messaging.http;

import ch.unisg.pitas.auctionhouse.application.port.out.auctions.JobDelegatedEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.JobDelegatedEventPort;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.fge.jackson.jsonpointer.JsonPointer;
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
public class PublishJobDelegatedEventHttpAdapter implements JobDelegatedEventPort {
    private static final Logger LOGGER = LogManager.getLogger(PublishJobDelegatedEventHttpAdapter.class);

    private final ConfigProperties config;

    @Override
    public void publishJobDeligatedEvent(JobDelegatedEvent event) {

        LOGGER.info("Inform Scheduler about delegation event: {}", event.auctionId().value());

        try {
            JsonPatch jsonPatch = new JsonPatch(List.of(
                new ReplaceOperation(new JsonPointer("/schedulerStatus"), new TextNode("RUNNING")),
                new ReplaceOperation(new JsonPointer("/workerId"), new TextNode(event.workerId()))));

            String requestBody = new ObjectMapper().writeValueAsString(jsonPatch);

            LOGGER.info("Sending worker executed event: {}", requestBody);

            String uri = config.getSchedulerUri() + "/scheduler/" + event.auctionId().value();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .header("Content-Type", "application/json-patch+json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            LOGGER.info("HTTP request sent successfully. Response Code: {}, Response Body: {}", response.statusCode(), response.body());

        } catch (JsonProcessingException e) {
            LOGGER.error("Failed to serialize JSON patch request", e);
        } catch (IOException | InterruptedException e) {
            LOGGER.error("Failed to send HTTP request", e);
        } catch (Exception e) {
            LOGGER.error("Failed to publish job delegation event", e);
        }
    }
}
