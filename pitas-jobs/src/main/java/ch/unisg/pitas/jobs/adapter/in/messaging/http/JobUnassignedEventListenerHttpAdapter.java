package ch.unisg.pitas.jobs.adapter.in.messaging.http;

import ch.unisg.pitas.jobs.adapter.in.formats.JobJsonPatchRepresentation;
import ch.unisg.pitas.jobs.application.port.in.JobStartedEvent;
import ch.unisg.pitas.jobs.application.port.in.JobStartedEventHandler;
import ch.unisg.pitas.jobs.application.port.in.JobUnassignedEvent;
import ch.unisg.pitas.jobs.application.port.in.JobUnassignedEventHandler;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.Job.JobId;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Listener for job started events. A job started event corresponds to a JSON Patch that attempts
 * to change the job's status to RUNNING.
 * <p>
 * See also {@link JobStartedEvent}, {@link Job}, and {@link JobEventHttpDispatcher}.
 */
@Component
@RequiredArgsConstructor
public class JobUnassignedEventListenerHttpAdapter extends JobEventListener {

    private final JobUnassignedEventHandler jobUnassignedEventHandler;

    /**
     * Handles the job started event.
     *
     * @param jobId   the identifier of the job for which an event was received
     * @param payload the JSON Patch payload of the HTTP PATCH request received for this job
     * @return true if the job started event was handled successfully, false otherwise
     */
    public boolean handleJobEvent(String jobId, JsonNode payload) throws JobNotFoundError {
        JobJsonPatchRepresentation representation = new JobJsonPatchRepresentation(payload);
        Optional<Job.ServiceProvider> serviceProvider = representation.extractFirstServiceProviderChange();

        JobUnassignedEvent jobUnassignedEvent = new JobUnassignedEvent(new JobId(jobId), serviceProvider.orElse(null));
        return jobUnassignedEventHandler.handleJobUnassigned(jobUnassignedEvent);
    }
}
