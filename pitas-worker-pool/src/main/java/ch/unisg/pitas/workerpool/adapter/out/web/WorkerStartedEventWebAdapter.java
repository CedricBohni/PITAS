package ch.unisg.pitas.workerpool.adapter.out.web;

import ch.unisg.pitas.common.ConfigProperties;
import ch.unisg.pitas.workerpool.application.port.out.WorkerStartedEvent;
import ch.unisg.pitas.workerpool.application.port.out.WorkerStartedEventPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.fge.jackson.jsonpointer.JsonPointer;
import com.github.fge.jsonpatch.JsonPatch;
import com.github.fge.jsonpatch.ReplaceOperation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

@Component
@Primary
public class WorkerStartedEventWebAdapter implements WorkerStartedEventPort {
    private static final Logger logger = LogManager.getLogger(WorkerStartedEventWebAdapter.class);

    @Autowired
    private ConfigProperties configProperties;

    @Override
    public void workerStarted(WorkerStartedEvent event) {
        logger.info("Worker started event: {}", event.workerId.getValue());

        try {
            var jsonPatch = new JsonPatch(List.of(
                new ReplaceOperation(new JsonPointer("/schedulerStatus"), new TextNode("RUNNING")),
                new ReplaceOperation(new JsonPointer("/workerId"), new TextNode(event.workerId.getValue()))));

            var requestBody = new ObjectMapper().writeValueAsString(jsonPatch);

            logger.info("Sending worker started event: {}", requestBody);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(configProperties.getSchedulerUri() + "/scheduler/" + event.schedulerId))
                .header("Content-Type", "application/json-patch+json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(requestBody))
                .build();


            client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }
}
