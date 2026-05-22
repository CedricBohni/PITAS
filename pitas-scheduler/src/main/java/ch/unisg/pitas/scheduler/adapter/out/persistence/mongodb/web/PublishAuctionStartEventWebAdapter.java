package ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb.web;

import ch.unisg.pitas.common.ConfigProperties;
import ch.unisg.pitas.common.format.JobJsonRepresentation;
import ch.unisg.pitas.scheduler.application.port.out.StartAuctionEvent;
import ch.unisg.pitas.scheduler.application.port.out.StartAuctionEventPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.fge.jackson.jsonpointer.JsonPointer;
import com.github.fge.jackson.jsonpointer.JsonPointerException;
import com.github.fge.jsonpatch.AddOperation;
import com.github.fge.jsonpatch.JsonPatch;
import com.github.fge.jsonpatch.ReplaceOperation;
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
import java.util.List;

@Component
@Primary
@RequiredArgsConstructor
public class PublishAuctionStartEventWebAdapter implements StartAuctionEventPort {

    private static final Logger logger = LogManager.getLogger(PublishAuctionStartEventWebAdapter.class);

    @Autowired
    private final ConfigProperties config;

    /**
     * publishes an auction in our local auction house and updates the jobs status in our local jobList
     *
     * @param event containing JobLocation and workerID of the updated scheduler
     */
    @Override
    public void publishStartAuctionEvent(StartAuctionEvent event) {
        try {

            // get entire job from Jobs
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(event.getSchedulerJobLocation().getValue()))
                .header("Content-Type", "application/json")
                .GET()
                .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            JobJsonRepresentation job = JobJsonRepresentation.deserialize(response.body());

            ObjectMapper mapper = new ObjectMapper();
            ObjectNode jsonPost = mapper.createObjectNode();
            jsonPost.put("jobId", job.getJobId());
            jsonPost.put("jobName", job.getJobName());
            jsonPost.put("jobType", job.getJobType());
            jsonPost.put("credits", job.getJobCredit());
            jsonPost.put("inputData", job.getInputData());
            jsonPost.put("deadline", 20000);

            var requestBody = new ObjectMapper().writeValueAsString(jsonPost);

            String endpoint = config.getAuctionHouseUri() + "/auctions/";
            request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("Content-Type", "application/auction-create+json")
                .method("POST", HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            logger.info("Sending Auction Started Event: {}", endpoint);

            client.send(request, HttpResponse.BodyHandlers.ofString());

        } catch (IOException | InterruptedException e) {
            logger.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }
}
