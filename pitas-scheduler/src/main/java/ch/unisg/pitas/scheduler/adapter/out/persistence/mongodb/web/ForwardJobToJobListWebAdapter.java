package ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb.web;

import ch.unisg.pitas.common.ConfigProperties;
import ch.unisg.pitas.scheduler.application.port.in.ForwardJobToJobListEvent;
import ch.unisg.pitas.scheduler.application.port.out.ForwardJobToJobListCommand;
import ch.unisg.pitas.scheduler.application.port.out.ForwardJobToJobListCommandPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Component
@Primary
@RequiredArgsConstructor
public class ForwardJobToJobListWebAdapter implements ForwardJobToJobListCommandPort {

    private static final Logger LOGGER = LogManager.getLogger(ForwardJobToJobListWebAdapter.class);


    @Autowired
    private ConfigProperties config;

    /**
     * forwards a job to the JobList service
     *
     * @param command containing the job
     */
    @Override
    public void forwardJobToJobListCommand(ForwardJobToJobListCommand command) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode jsonPost = mapper.createObjectNode();
            jsonPost.put("jobName", command.jobName());
            jsonPost.put("inputData", command.inputData());
            jsonPost.put("jobType", command.jobType());
            jsonPost.put("jobCredit", command.jobCredit());
            jsonPost.put("originalJobUri", command.originalJobUri());

            var requestBody = new ObjectMapper().writeValueAsString(jsonPost);

            String endpoint = config.getJobListUri() + "/jobs/";
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("Content-Type", "application/job+json")
                .method("POST", HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            LOGGER.info("Sending create Job event to: {}", endpoint);

            client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            LOGGER.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }
}
