package ch.unisg.pitas.scheduler.adapter.in.messaging.http;

import ch.unisg.pitas.scheduler.adapter.in.formats.SchedulerJsonPatchRepresentation;
import ch.unisg.pitas.scheduler.adapter.in.messaging.UnknownEventException;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;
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
 * This RESTController handles incoming events regarding updates from the Worker-pool while a job is being executed
 */

@RestController
@RequiredArgsConstructor
public class WorkerEventHttpDispatcher {

    private static final Logger LOGGER = LogManager.getLogger(WorkerEventHttpDispatcher.class);


    @Autowired
    private Environment environment;

    private final WorkerStartedEventListenerHttpAdapter workerStartedEventListenerHttpAdapter;
    private final WorkerExecutedEventListenerHttpAdapter workerExecutedEventListenerHttpAdapter;
    private final JobUnassignedEventListenerHttpAdapter jobUnassignedEventListenerHttpAdapter;

    /**
     * Handles HTTP PATCH requests with a JSON Patch payload. Routes the requests based on
     * the operations requested in the patch. In this implementation, one HTTP Patch request is
     * mapped to at most one domain event.
     * <p>
     * MEDIA_TYPE = "application/json-patch+json"
     *
     * @param schedulerId the local identifier of the scheduler that is to be updated;
     *                    this identifier is extracted from the scheduler's URI
     * @param payload     the requested patch for this scheduler
     * @return 200 OK and boolean true after processing the event; 404 Not Found if
     * the request URI does not match any scheduler; 400 Bad Request if the request is invalid
     */
    @PatchMapping(path = "/scheduler/{schedulerId}", consumes = {SchedulerJsonPatchRepresentation.MEDIA_TYPE})
    public ResponseEntity<Void> dispatchJobEvents(@PathVariable("schedulerId") String schedulerId,
                                                  @RequestBody JsonNode payload) {
        LOGGER.info("Received patch for scheduler with payload: {}", payload.toString());
        try {
            JsonPatch.fromJson(payload);

            SchedulerJsonPatchRepresentation representation = new SchedulerJsonPatchRepresentation(payload);
            Optional<Scheduler.Status> status = representation.extractFirstSchedulerStatusChange();

            WorkerEventListener listener = null;

            if (status.isPresent()) {
                switch (status.get()) {
                    case RUNNING -> listener = workerStartedEventListenerHttpAdapter;
                    case EXECUTED -> listener = workerExecutedEventListenerHttpAdapter;
                    case UNASSIGNED -> listener = jobUnassignedEventListenerHttpAdapter;
                }
            }

            if (listener == null) {
                throw new UnknownEventException();
            }

            listener.handleWorkerEvent(schedulerId, payload);

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.LOCATION, environment.getProperty("baseuri")
                + "scheduler/" + schedulerId);
            return new ResponseEntity<>(responseHeaders, HttpStatus.OK);

        } catch (SchedulerNotFoundError e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        } catch (IOException | RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
