package ch.unisg.pitas.jobs.adapter.in.messaging.http;

import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import com.fasterxml.jackson.databind.JsonNode;

/**
 * Abstract class that handles events specific to a Job. Events are received via an HTTP PATCH
 * request for a given job and dispatched to Job event listeners (see {@link JobEventHttpDispatcher}).
 * Each listener must implement the abstract method {@link #handleJobEvent(String, JsonNode)}, which
 * may require additional event-specific validations.
 */
public abstract class JobEventListener {

    /**
     * This abstract method handles a job event and returns a boolean after the event was handled.
     *
     * @param jobId   the identifier of the job for which an event was received
     * @param payload the JSON Patch payload of the HTTP PATCH request received for this job
     * @throws JobNotFoundError
     */
    public abstract boolean handleJobEvent(String jobId, JsonNode payload) throws JobNotFoundError;
}
