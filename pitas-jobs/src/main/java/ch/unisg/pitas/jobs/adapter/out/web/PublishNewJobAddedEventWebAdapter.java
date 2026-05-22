package ch.unisg.pitas.jobs.adapter.out.web;

import ch.unisg.pitas.jobs.application.port.out.NewJobAddedEvent;
import ch.unisg.pitas.jobs.application.port.out.NewJobAddedEventPort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;

@Component
@Primary
public class PublishNewJobAddedEventWebAdapter implements NewJobAddedEventPort {

    @Autowired
    private Environment environment;

    @Value("${baseuri.PitasScheduler}")
    private String serverScheduler;

    @Value("${baseuri.PitasJobs}")
    private String serverJobs;

    private static final Logger logger = LogManager.getLogger(PublishNewJobAddedEventWebAdapter.class);

    @Override
    public void publishNewJobAddedEvent(NewJobAddedEvent event) {

        //Here we would need to work with DTOs in case the payload of calls becomes more complex

        var values = new HashMap<String, String>() {{
            put("jobLocation", serverJobs + "/jobs/" + event.jobId.value());
            put("jobType", event.jobType.getValue());
            if (event.inputData != null) {
                put("inputData", event.inputData.getValue());
            }
            if (event.originalJobUri != null) {
                put("originalJobUri", event.originalJobUri.getValue());
            }
            //put("joblist",event.jobListName.getValue());
        }};

        var objectMapper = new ObjectMapper();
        String requestBody = null;
        try {
            requestBody = objectMapper.writeValueAsString(values);
        } catch (JsonProcessingException e) {
            logger.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(serverScheduler + "/internal/job/"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build();

        try {
            client.send(request, HttpResponse.BodyHandlers.ofString());
            logger.info("New Job event sent to scheduler: {}", request.uri().toString());
        } catch (IOException | InterruptedException e) {
            logger.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }
}
