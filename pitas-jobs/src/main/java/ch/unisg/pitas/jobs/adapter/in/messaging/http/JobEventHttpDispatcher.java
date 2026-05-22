package ch.unisg.pitas.jobs.adapter.in.messaging.http;

import ch.unisg.pitas.jobs.adapter.in.formats.JobJsonPatchRepresentation;
import ch.unisg.pitas.jobs.adapter.in.messaging.UnknownEventException;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import com.fasterxml.jackson.databind.JsonNode;
import com.github.fge.jsonpatch.JsonPatch;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Optional;


/**
 * This REST Controller handles HTTP PATCH requests for updating the representational state of Job
 * resources. Each request to update the representational state of a Job resource can correspond to
 * at most one integration event. Request payloads use the
 * <a href="http://jsonpatch.com/">JSON PATCH</a> format and media type.
 * <p>
 * A JSON Patch can contain multiple operations (e.g., add, remove, replace) for updating various
 * parts of a job's representations. One or more JSON Patch operations can represent an integration
 * event. Therefore, the events can only be determined by inspecting the requested patch (e.g., a request
 * to change a job's status from RUNNING to EXECUTED). This class is responsible to inspect requested
 * patches, identify events, and to route them to appropriate listeners.
 * <p>
 * For more details on JSON Patch, see: <a href="http://jsonpatch.com/">http://jsonpatch.com/</a>
 * For some sample HTTP requests, see the README.
 */
@RestController
@RequiredArgsConstructor
public class JobEventHttpDispatcher {
    // The standard media type for JSON Patch registered with IANA
    // See: https://www.iana.org/assignments/media-types/application/json-patch+json
    private final static String JSON_PATCH_MEDIA_TYPE = "application/json-patch+json";
    private static final Logger logger = LogManager.getLogger(JobEventHttpDispatcher.class);
    private final JobAssignedEventListenerHttpAdapter jobAssignedEventListenerHttpAdapter;
    private final JobUnassignedEventListenerHttpAdapter jobUnassignedEventListenerHttpAdapter;
    private final JobStartedEventListenerHttpAdapter jobStartedEventListenerHttpAdapter;
    private final JobExecutedEventListenerHttpAdapter jobExecutedEventListenerHttpAdapter;
    // Used to retrieve properties from application.properties
    @Autowired
    private Environment environment;

    /**
     * Handles HTTP PATCH requests with a JSON Patch payload. Routes the requests based on
     * the operations requested in the patch. In this implementation, one HTTP Patch request is
     * mapped to at most one domain event.
     *
     * @param jobId   the local (i.e., implementation-specific) identifier of the job to the patched;
     *                this identifier is extracted from the job's URI
     * @param payload the requested patch for this job
     * @return 200 OK and boolean true after processing the event; 404 Not Found if
     * the request URI does not match any job; 400 Bad Request if the request is invalid
     */
    @PatchMapping(path = "/jobs/{jobId}", consumes = {JSON_PATCH_MEDIA_TYPE})
    public ResponseEntity<Void> dispatchJobEvents(@PathVariable("jobId") String jobId,
                                                  @RequestBody JsonNode payload) {
        try {
            // Throw an exception if the JSON Patch format is invalid. This call is only used to
            // validate the JSON PATCH syntax.
            JsonPatch.fromJson(payload);

            // Check for known events and route the events to appropriate listeners
            JobJsonPatchRepresentation representation = new JobJsonPatchRepresentation(payload);
            Optional<Job.Status> status = representation.extractFirstJobStatusChange();

            logger.info("Event Status Joblist: {}", status.isPresent() ? status.get() : "Optional leer");

            JobEventListener listener = null;

            // Route events related to job status changes
            if (status.isPresent()) {
                switch (status.get()) {
                    case ASSIGNED -> listener = jobAssignedEventListenerHttpAdapter;
                    case RUNNING -> listener = jobStartedEventListenerHttpAdapter;
                    case EXECUTED -> listener = jobExecutedEventListenerHttpAdapter;
                    case UNASSIGNED -> listener = jobUnassignedEventListenerHttpAdapter;
                }
            }

            if (listener == null) {
                // The HTTP PATCH request is valid, but the patch does not match any known event
                throw new UnknownEventException();
            }

            listener.handleJobEvent(jobId, payload);

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.LOCATION, environment.getProperty("baseuri")
                + "jobs/" + jobId);
            return new ResponseEntity<>(responseHeaders, HttpStatus.OK);
        } catch (JobNotFoundError e) {
            logger.error(e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        } catch (IOException | RuntimeException e) {
            logger.error(e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}
