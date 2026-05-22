package ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb.web;

import ch.unisg.pitas.scheduler.application.port.out.WorkerAssignedEvent;
import ch.unisg.pitas.scheduler.application.port.out.WorkerAssignedEventPort;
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
public class PublishWorkerAssignedEventWebAdapter implements WorkerAssignedEventPort {

    private static final Logger logger = LogManager.getLogger(PublishWorkerAssignedEventWebAdapter.class);

    private final HttpClient client;

    @Value("${baseuri.PitasWorkerPool}")
    private String workerServer;

    /**
     * sends an event to the worker-pool, giving all necessary information for the execution of the worker
     *
     * @param event containing schedulerId and potential input data needed for the execution of the worker
     */
    @Override
    public void publishWorkerAssignedEvent(WorkerAssignedEvent event) {

        try {

            var jsonPatch = new JsonPatch(List.of(
                new ReplaceOperation(new JsonPointer("/inputData"), new TextNode(event.schedulerInputData != null ? event.schedulerInputData.getValue() : "")),
                new ReplaceOperation(new JsonPointer("/schedulerID"), new TextNode(event.schedulerId.getValue()))));

            var requestBody = new ObjectMapper().writeValueAsString(jsonPatch);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(workerServer + "/startworker/" + event.schedulerWorkerId.getValue()))
                .header("Content-Type", "application/worker-patch+json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            logger.info("Sending Job Assign Event: {}", event.schedulerId.getValue());

            client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | JsonPointerException | InterruptedException e) {
            logger.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }
}
