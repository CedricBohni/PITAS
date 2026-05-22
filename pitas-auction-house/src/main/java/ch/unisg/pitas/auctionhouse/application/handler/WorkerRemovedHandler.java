package ch.unisg.pitas.auctionhouse.application.handler;

import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerRemovedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerRemovedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

/**
 * Handler for worker removed events. It removes the worker from this auction house's worker
 * registry.
 */
@Component
public class WorkerRemovedHandler implements WorkerRemovedEventHandler {

    private static final Logger LOGGER = LogManager.getLogger(WorkerRemovedHandler.class);

    @Override
    public void handleWorkerRemovedEvent(WorkerRemovedEvent workerRemovedEvent) {
        try {
            WorkerRegistry.getInstance().removeWorker(workerRemovedEvent.getWorkerId());
            LOGGER.info("Successfully removed worker with ID: {}", workerRemovedEvent.getWorkerId());
        } catch (Exception e) {
            LOGGER.error("Failed to remove worker with ID: {}", workerRemovedEvent.getWorkerId(), e);
            throw e;
        }
    }
}
