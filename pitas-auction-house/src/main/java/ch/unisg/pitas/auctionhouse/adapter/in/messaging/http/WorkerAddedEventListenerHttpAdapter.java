package ch.unisg.pitas.auctionhouse.adapter.in.messaging.http;

import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerAddedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerAddedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Template for receiving a worker added event via HTTP.
 * Note: This class is only meant as a starting point. You should modify this class as you see fit!
 */
@RestController
@RequiredArgsConstructor
public class WorkerAddedEventListenerHttpAdapter {

    private static final Logger LOGGER = LogManager.getLogger(WorkerAddedEventListenerHttpAdapter.class);

    private final WorkerAddedEventHandler workerAddedEventHandler;

    @PostMapping(path = "/workers/{jobType}/{workerId}")
    public ResponseEntity<Void> handleWorkerAddedEvent(@PathVariable("jobType") String jobType,
                                                       @PathVariable("workerId") String workerId) {

        LOGGER.info("Received request to add worker with ID: {} for job type: {}", workerId, jobType);

        try {
            WorkerAddedEvent workerAddedEvent = new WorkerAddedEvent(
                new WorkerRegistry.WorkerIdentifier(workerId),
                new AuctionedJob.JobType(jobType)
            );

            workerAddedEventHandler.handleNewWorkerEvent(workerAddedEvent);

            LOGGER.info("Successfully added worker with ID: {} for job type: {}", workerId, jobType);
            return ResponseEntity.noContent().build();

        } catch (Exception e) {
            LOGGER.error("Failed to add worker with ID: {} for job type: {}", workerId, jobType, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
