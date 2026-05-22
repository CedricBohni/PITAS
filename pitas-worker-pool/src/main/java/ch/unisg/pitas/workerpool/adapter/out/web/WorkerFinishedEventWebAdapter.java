package ch.unisg.pitas.workerpool.adapter.out.web;

import ch.unisg.pitas.common.ConfigProperties;
import ch.unisg.pitas.workerpool.application.port.out.WorkerFinishedEvent;
import ch.unisg.pitas.workerpool.application.port.out.WorkerFinshedEventPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.fge.jackson.jsonpointer.JsonPointer;
import com.github.fge.jsonpatch.AddOperation;
import com.github.fge.jsonpatch.JsonPatch;
import com.github.fge.jsonpatch.ReplaceOperation;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
@Primary
public class WorkerFinishedEventWebAdapter implements WorkerFinshedEventPort {
    private static final Logger logger = LogManager.getLogger(WorkerFinishedEventWebAdapter.class);

    @Autowired
    private final ConfigProperties config;


    @Override
    public void workerFinished(WorkerFinishedEvent event) {

        logger.info("Worker finished event: {}", event.outputData);

        try {
            var jsonPatch = new JsonPatch(List.of(
                new ReplaceOperation(new JsonPointer("/schedulerStatus"), new TextNode("EXECUTED")),
                new ReplaceOperation(new JsonPointer("/workerId"), new TextNode(event.workerId.getValue())),
                new AddOperation(new JsonPointer("/outputData"), new TextNode(event.outputData.getValue()))));

            var requestBody = new ObjectMapper().writeValueAsString(jsonPatch);

            logger.info("Sending Worker Finished Event: {}", requestBody);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(config.getSchedulerUri() + "/scheduler/" + event.schedulerId))
                .header("Content-Type", "application/json-patch+json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(requestBody))
                .build();


            client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }
}
