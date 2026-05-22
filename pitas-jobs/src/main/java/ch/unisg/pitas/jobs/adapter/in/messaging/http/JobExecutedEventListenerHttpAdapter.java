package ch.unisg.pitas.jobs.adapter.in.messaging.http;

import ch.unisg.pitas.jobs.adapter.in.formats.JobJsonPatchRepresentation;
import ch.unisg.pitas.jobs.application.port.in.JobExecutedEvent;
import ch.unisg.pitas.jobs.application.port.in.JobExecutedEventHandler;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Listener for job executed events. A job executed event corresponds to a JSON Patch that attempts
 * to change the job's status to EXECUTED, and may also add an
 * output result.
 * <p>
 * See also {@link JobExecutedEvent}, {@link Job}, and {@link JobEventHttpDispatcher}.
 */
@Component
@RequiredArgsConstructor
public class JobExecutedEventListenerHttpAdapter extends JobEventListener {

    private final JobExecutedEventHandler jobExecutedEventHandler;

    private static final Logger logger = LogManager.getLogger(JobExecutedEventListenerHttpAdapter.class);

    /**
     * Handles the job executed event.
     *
     * @param jobId   the identifier of the job for which an event was received
     * @param payload the JSON Patch payload of the HTTP PATCH request received for this job
     * @return true if the job executed event was handled successfully, false otherwise
     */
    public boolean handleJobEvent(String jobId, JsonNode payload) throws JobNotFoundError {
        JobJsonPatchRepresentation representation = new JobJsonPatchRepresentation(payload);

        Optional<Job.ServiceProvider> serviceProvider = representation.extractFirstServiceProviderChange();
        Optional<Job.OutputData> outputData = representation.extractFirstOutputDataAddition();

        logger.info("Job Executed OutputData:  {}", outputData);

        JobExecutedEvent jobExecutedEvent = new JobExecutedEvent(new Job.JobId(jobId),
            serviceProvider.orElse(null), outputData.orElse(null));

        return jobExecutedEventHandler.handleJobExecuted(jobExecutedEvent);
    }
}
