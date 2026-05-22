package ch.unisg.pitas.auctionhouse.adapter.in.messaging.http;

import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerRemovedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerRemovedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Template for receiving a worker removed event via HTTP.
 * Note: This class is only meant as a starting point. You should modify this class as you see fit!
 */
@RestController
@RequiredArgsConstructor
public class WorkerRemovedEventListenerHttpAdapter {

    private static final Logger LOGGER = LogManager.getLogger(WorkerRemovedEventListenerHttpAdapter.class);

    private final WorkerRemovedEventHandler workerRemovedEventHandler;

    @DeleteMapping(path = "/workers/{workerId}")
    public ResponseEntity<Void> handleWorkerRemovedEvent(@PathVariable("workerId") String workerId) {
        LOGGER.info("Received request to remove worker with ID: {}", workerId);

        try {
            WorkerRemovedEvent workerRemovedEvent = new WorkerRemovedEvent(
                new WorkerRegistry.WorkerIdentifier(workerId)
            );

            workerRemovedEventHandler.handleWorkerRemovedEvent(workerRemovedEvent);

            LOGGER.info("Successfully removed worker with ID: {}", workerId);
            return ResponseEntity.noContent().build();

        } catch (Exception e) {
            LOGGER.error("Failed to remove worker with ID: {}", workerId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
