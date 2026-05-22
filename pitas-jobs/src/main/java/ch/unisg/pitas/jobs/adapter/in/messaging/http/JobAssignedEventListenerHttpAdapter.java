package ch.unisg.pitas.jobs.adapter.in.messaging.http;

import ch.unisg.pitas.jobs.adapter.in.formats.JobJsonPatchRepresentation;
import ch.unisg.pitas.jobs.application.port.in.JobAssignedEvent;
import ch.unisg.pitas.jobs.application.port.in.JobAssignedEventHandler;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.Job.JobId;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Listener for job assigned events. A job assigned event corresponds to a JSON Patch that attempts
 * to change the job's status to ASSIGNED and may also add/replace a service provider (i.e., to what
 * group the job was assigned). This implementation does not impose that a job assigned event
 * includes the service provider (i.e., can be null).
 * <p>
 * See also {@link JobAssignedEvent}, {@link Job}, and {@link JobEventHttpDispatcher}.
 */
@Component
@RequiredArgsConstructor
public class JobAssignedEventListenerHttpAdapter extends JobEventListener {

    private final JobAssignedEventHandler jobAssignedEventHandler;

    /**
     * Handles the job assigned event.
     *
     * @param jobId   the identifier of the job for which an event was received
     * @param payload the JSON Patch payload of the HTTP PATCH request received for this job
     * @return true if the job assigned event was handled successfully, false otherwise
     */
    public boolean handleJobEvent(String jobId, JsonNode payload) throws JobNotFoundError {
        JobJsonPatchRepresentation representation = new JobJsonPatchRepresentation(payload);
        Optional<Job.ServiceProvider> serviceProvider = representation.extractFirstServiceProviderChange();

        JobAssignedEvent jobAssignedEvent = new JobAssignedEvent(new JobId(jobId), serviceProvider.orElse(null));

        return jobAssignedEventHandler.handleJobAssigned(jobAssignedEvent);
    }
}
