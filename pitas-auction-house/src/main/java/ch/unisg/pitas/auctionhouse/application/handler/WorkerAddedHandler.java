package ch.unisg.pitas.auctionhouse.application.handler;

import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerAddedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerAddedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

@Component
public class WorkerAddedHandler implements WorkerAddedEventHandler {

    private static final Logger LOGGER = LogManager.getLogger(WorkerAddedHandler.class);

    @Override
    public void handleNewWorkerEvent(WorkerAddedEvent workerAddedEvent) {
        try {
            WorkerRegistry.getInstance().addWorker(workerAddedEvent.getJobType(), workerAddedEvent.getWorkerId());
            LOGGER.info("Successfully added worker with ID: {} for job type: {}", workerAddedEvent.getWorkerId().value(), workerAddedEvent.getJobType().value());
        } catch (Exception e) {
            LOGGER.error("Failed to add worker with ID: {} for job type: {}", workerAddedEvent.getWorkerId(), workerAddedEvent.getJobType(), e);
            throw e;
        }
    }
}
