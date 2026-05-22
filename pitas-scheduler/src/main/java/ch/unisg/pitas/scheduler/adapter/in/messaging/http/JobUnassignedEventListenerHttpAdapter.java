package ch.unisg.pitas.scheduler.adapter.in.messaging.http;

import ch.unisg.pitas.scheduler.adapter.in.formats.SchedulerJsonPatchRepresentation;
import ch.unisg.pitas.scheduler.application.port.in.SchedulerUnassignedEvent;
import ch.unisg.pitas.scheduler.application.port.in.SchedulerUnassignedEventHandler;
import ch.unisg.pitas.scheduler.application.port.in.WorkerStartedEvent;
import ch.unisg.pitas.scheduler.application.port.in.WorkerStartedEventHandler;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;


@Component
@RequiredArgsConstructor
public class JobUnassignedEventListenerHttpAdapter extends WorkerEventListener {

    private final SchedulerUnassignedEventHandler schedulerUnassignedEventHandler;

    /**
     * Handles the event from the worker-pool when the worker has finished the started of the execution of a job
     * An Event is created and then passed to the {@link WorkerStartedEventHandler} for further processing.
     *
     * @param schedulerID the identifier of the scheduler for which an event was received
     * @param payload     a JsonNode that contains the needed information about the event
     * @throws SchedulerNotFoundError
     */
    public void handleWorkerEvent(String schedulerID, JsonNode payload) throws SchedulerNotFoundError {
        SchedulerJsonPatchRepresentation representation = new SchedulerJsonPatchRepresentation(payload);

        Optional<Scheduler.SchedulerWorkerId> workerId = representation.extractFirstWorkerIdChange();

        SchedulerUnassignedEvent schedulerUnassignedEvent = new SchedulerUnassignedEvent(new Scheduler.SchedulerId(schedulerID), workerId.orElse(null));
        schedulerUnassignedEventHandler.handleSchedulerUnassignedEvent(schedulerUnassignedEvent);
    }
}
