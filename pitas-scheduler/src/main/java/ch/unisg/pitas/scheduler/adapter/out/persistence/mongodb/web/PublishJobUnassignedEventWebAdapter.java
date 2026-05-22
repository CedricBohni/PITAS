package ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb.web;

import ch.unisg.pitas.scheduler.application.port.out.JobAssignedEvent;
import ch.unisg.pitas.scheduler.application.port.out.JobAssignedEventPort;
import ch.unisg.pitas.scheduler.application.port.out.JobUnassignedEvent;
import ch.unisg.pitas.scheduler.application.port.out.JobUnassignedEventPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.fge.jackson.jsonpointer.JsonPointer;
import com.github.fge.jackson.jsonpointer.JsonPointerException;
import com.github.fge.jsonpatch.JsonPatch;
import com.github.fge.jsonpatch.ReplaceOperation;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

@Component
@Primary
@RequiredArgsConstructor
public class PublishJobUnassignedEventWebAdapter implements JobUnassignedEventPort {

    private static final Logger logger = LogManager.getLogger(PublishJobUnassignedEventWebAdapter.class);

    private final HttpClient client;

    @Value("${baseuri.PitasWorkerPool}")
    private String workerServer;

    /**
     * publishes a status update "ASSIGN" PATCH event for jobs containing the worker location
     *
     * @param event containing JobLocation and workerID of the updated scheduler
     */
    @Override
    public void publishJobUnassignedEvent(JobUnassignedEvent event) {

        try {
            var jsonPatch = new JsonPatch(List.of(
                new ReplaceOperation(new JsonPointer("/jobStatus"), new TextNode("UNASSIGNED")),
                new ReplaceOperation(new JsonPointer("/serviceProvider"), new TextNode(""))));

            var requestBody = new ObjectMapper().writeValueAsString(jsonPatch);

            logger.info("Event of publish unassign event: {}", event.schedulerJobLocation);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(event.schedulerJobLocation.getValue()))
                .header("Content-Type", "application/json-patch+json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            logger.info("Sending Job Unassigned Event: {}", event.schedulerJobLocation.getValue());

            client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | JsonPointerException | InterruptedException e) {
            logger.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

}
