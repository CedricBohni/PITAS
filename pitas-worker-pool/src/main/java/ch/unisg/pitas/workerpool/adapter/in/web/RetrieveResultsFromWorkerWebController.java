package ch.unisg.pitas.workerpool.adapter.in.web;

import ch.unisg.pitas.workerpool.application.port.in.WorkerExecutedEvent;
import ch.unisg.pitas.workerpool.application.port.in.WorkerExecutedEventHandler;
import ch.unisg.pitas.workerpool.application.port.out.ExecuteWorkerPort;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

@Component
@Primary
public class RetrieveResultsFromWorkerWebController implements ExecuteWorkerPort {

    // This is the base URI of the service interested in this event.
    // Here we assume that we directly send this event to a specific, known service via REST.
    // In my setup the service is running locally as separate Spring Boot application.
    @Autowired
    private Environment environment;

    @Autowired
    public WorkerExecutedEventHandler workerExecutedEventHandler;

    private static final Logger logger = LogManager.getLogger(AddNewWorkerToWorkerListWebController.class);

    @Override
    public void executeWorker(WorkerList workerList, Worker worker, String schedulerId) {

        //Call Worker (Adder, Joker)
        HttpClient client = HttpClient.newHttpClient();

        try {
            Map<String, Object> jsonObject = new HashMap<>();
            jsonObject.put("inputData", worker.getInputData().getValue());

            String requestBody = mapToJsonString(jsonObject);

            String UriDoJob = worker.getWorkerServiceOriginalURI().getValue() + "/dojob/";

            logger.info("Start Worker: {}", UriDoJob);
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(UriDoJob))
                .header("Content-Type", "application/json")
                .method("POST", HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            logger.info("Response Worker: {}", response.body());

            String responseBody = response.body();

            WorkerExecutedEvent workerExecutedEvent = new WorkerExecutedEvent(worker.getWorkerId(),
                new Worker.OutputData(responseBody), worker.getWorkerServiceOriginalURI(), schedulerId);

            logger.info("Worker Executed Event: {}", workerExecutedEvent);

            workerExecutedEventHandler.handleWorkerExecuted(workerExecutedEvent);

        } catch (IOException | InterruptedException e) {
            logger.error(e.getMessage(), e);
            throw new RuntimeException(e);
        } catch (WorkerNotFoundError e) {
            logger.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    private String mapToJsonString(Map<String, Object> map) {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{");

        // Iterate through the map entries
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            jsonBuilder.append("\"").append(entry.getKey()).append("\":");

            // Append the value, adding quotes if it's a String
            if (entry.getValue() instanceof String) {
                jsonBuilder.append("\"").append(entry.getValue()).append("\"");
            } else {
                jsonBuilder.append(entry.getValue());
            }
            jsonBuilder.append(",");
        }

        // Remove the trailing comma
        if (jsonBuilder.length() > 1) {
            jsonBuilder.deleteCharAt(jsonBuilder.length() - 1);
        }

        jsonBuilder.append("}");
        return jsonBuilder.toString();
    }
}
