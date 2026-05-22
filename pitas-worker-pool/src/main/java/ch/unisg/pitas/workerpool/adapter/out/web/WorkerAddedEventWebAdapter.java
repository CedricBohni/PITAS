package ch.unisg.pitas.workerpool.adapter.out.web;

import ch.unisg.pitas.common.ConfigProperties;
import ch.unisg.pitas.workerpool.application.port.out.WorkerAddedEvent;
import ch.unisg.pitas.workerpool.application.port.out.WorkerAddedEventPort;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Component
@RequiredArgsConstructor
@Primary
public class WorkerAddedEventWebAdapter implements WorkerAddedEventPort {
    private static final Logger LOGGER = LogManager.getLogger(WorkerAddedEventWebAdapter.class);

    @Autowired
    private final ConfigProperties config;

    @Override
    public void workerAdded(WorkerAddedEvent workerAddedEvent) {
        LOGGER.info("Worker Added event publishing: {}", workerAddedEvent.workerId().getValue());

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(config.getAuctionHouseUri()+"/workers/"+workerAddedEvent.workerType().getValue()+"/"+workerAddedEvent.workerId().getValue()))
                .header("Content-Type", "application/job+json")
                .method("POST", HttpRequest.BodyPublishers.noBody())
                .build();

            LOGGER.info("Sending Worker added event: {}", workerAddedEvent.workerId().getValue());

            client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            LOGGER.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }
}
