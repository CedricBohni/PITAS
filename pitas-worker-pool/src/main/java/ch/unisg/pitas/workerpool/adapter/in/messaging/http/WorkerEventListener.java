package ch.unisg.pitas.workerpool.adapter.in.messaging.http;

import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import com.fasterxml.jackson.databind.JsonNode;

/**
 * Abstract class that handles events specific to a Job. Events are received via an HTTP PATCH
 * request for a given job and dispatched to Job event listeners (see {@link WorkerEventHttpDispatcher}).
 * Each listener must implement the abstract method {@link #handleWorkerEvent(String, JsonNode)}, which
 * may require additional event-specific validations.
 */
public abstract class WorkerEventListener {

    /**
     * This abstract method handles a job event and returns a boolean after the event was handled.
     *
     * @param workerId the identifier of the job for which an event was received
     * @throws WorkerNotFoundError
     */
    public abstract boolean handleWorkerEvent(String workerId, JsonNode payload) throws WorkerNotFoundError;
}
