package ch.unisg.pitas.scheduler.adapter.in.messaging.http;

import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;
import com.fasterxml.jackson.databind.JsonNode;

/**
 * Abstract class that handles event from the worker-pool from (see {@link WorkerEventHttpDispatcher}).
 * Each listener must implement the abstract method {@link #handleWorkerEvent(String, JsonNode)}, which
 * may require additional event-specific validations.
 */
public abstract class WorkerEventListener {

    /**
     * This abstract method handles a event from the worker-pool and returns a boolean after the event was handled.
     *
     * @param schedulerId the identifier of the scheduler for which an event was received
     * @param payload     a JsonNode that contains the needed information about the event
     * @throws SchedulerNotFoundError
     */
    public abstract void handleWorkerEvent(String schedulerId, JsonNode payload) throws SchedulerNotFoundError;
}
