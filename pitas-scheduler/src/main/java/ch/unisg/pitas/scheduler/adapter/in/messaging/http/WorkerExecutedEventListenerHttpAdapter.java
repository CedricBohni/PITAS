package ch.unisg.pitas.scheduler.adapter.in.messaging.http;

import ch.unisg.pitas.scheduler.adapter.in.formats.SchedulerJsonPatchRepresentation;
import ch.unisg.pitas.scheduler.application.port.in.WorkerExecutedEvent;
import ch.unisg.pitas.scheduler.application.port.in.WorkerExecutedEventHandler;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import java.util.Optional;


@Component
@RequiredArgsConstructor
public class WorkerExecutedEventListenerHttpAdapter extends WorkerEventListener {

    private final WorkerExecutedEventHandler workerExecutedEventHandler;

    private static final Logger logger = LogManager.getLogger(WorkerExecutedEventListenerHttpAdapter.class);

    /**
     * Handles the event from the worker-pool when the worker has finished the execution of a job and sends us the output
     * An Event is created and then passed to the {@link WorkerExecutedEventHandler} for further processing.
     *
     * @param schedulerId the identifier of the scheduler for which an event was received
     * @param payload     a JsonNode that contains the needed information about the event
     * @throws SchedulerNotFoundError
     */
    public void handleWorkerEvent(String schedulerId, JsonNode payload) throws SchedulerNotFoundError {

        logger.info("Received worker Executed event for scheduler: {}", payload);

        SchedulerJsonPatchRepresentation representation = new SchedulerJsonPatchRepresentation(payload);

        Optional<Scheduler.SchedulerWorkerId> workerId = representation.extractFirstWorkerIdChange();
        Optional<Scheduler.SchedulerOutputData> outputData = representation.extractFirstOutputDataAddition();

        logger.info("Output from worker: {}", outputData);

        WorkerExecutedEvent jobExecutedEvent = new WorkerExecutedEvent(new Scheduler.SchedulerId(schedulerId), workerId.orElse(null),
            outputData.orElse(null));

        workerExecutedEventHandler.handleWorkerExecuted(jobExecutedEvent);
    }
}
