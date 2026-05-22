package ch.unisg.pitas.auctionhouse.adapter.out.web;

import ch.unisg.pitas.auctionhouse.application.port.out.auctions.CreateJobWonAuctionEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.CreateJobWonAuctionPort;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * We won an auction and need to do the job.
 * This class sends the job to our internal scheduler which creates the job in the joblist
 */
@Component
@RequiredArgsConstructor
public class CreateJobHttpAdapter implements CreateJobWonAuctionPort {
    private static final Logger LOGGER = LogManager.getLogger(CreateJobHttpAdapter.class);

    private final ConfigProperties config;

    @Override
    public void createJobInScheduler(CreateJobWonAuctionEvent event) {
        String endpoint = config.getSchedulerUri() + "/internal/auction/won";

        LOGGER.info("Preparing to send Auction Won Event to Scheduler at endpoint: {}", endpoint);

        try {
            String requestBody = getRequestBody(event);
            LOGGER.debug("Auction Won Event Payload: {}", requestBody);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("Content-Type", "application/json")
                .method("POST", HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            LOGGER.info("Sending Auction Won Event to Scheduler.");

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();
            if (statusCode >= 200 && statusCode < 300) {
                LOGGER.info("Successfully sent Auction Won Event. Response code: {}", statusCode);
            } else {
                LOGGER.error("Failed to send Auction Won Event. Response code: {}, Response body: {}",
                    statusCode, response.body());
            }

        } catch (IOException e) {
            LOGGER.error("I/O error occurred while sending Auction Won Event to Scheduler. Message: {}", e.getMessage(), e);
            throw new RuntimeException("I/O error while creating job in Scheduler.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.error("Request was interrupted while sending Auction Won Event to Scheduler. Message: {}", e.getMessage(), e);
            throw new RuntimeException("Request interrupted while creating job in Scheduler.", e);
        } catch (Exception e) {
            LOGGER.error("Unexpected error occurred while sending Auction Won Event to Scheduler. Message: {}", e.getMessage(), e);
            throw new RuntimeException("Unexpected error while creating job in Scheduler.", e);
        }
    }

    private static String getRequestBody(CreateJobWonAuctionEvent event) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode jsonPayload = mapper.createObjectNode();
        jsonPayload.put("jobType", event.auctionedJob().getJobType().value());
        jsonPayload.put("jobCredit", event.auctionedJob().getCredits().value());
        jsonPayload.put("originalJobUri", event.callback());
        jsonPayload.put("jobName", event.auctionedJob().getJobName().value());
        if (event.auctionedJob().getInputData() != null) {
            jsonPayload.put("inputData", event.auctionedJob().getInputData().value());
        }

        return mapper.writeValueAsString(jsonPayload);
    }
}
