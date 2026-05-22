package ch.unisg.pitas.workerpool.adapter.in.messaging.http;

import ch.unisg.pitas.workerpool.adapter.in.formats.WorkerJsonPatchRepresentation;
import ch.unisg.pitas.workerpool.adapter.in.messaging.UnknownEventException;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import com.fasterxml.jackson.databind.JsonNode;
import com.github.fge.jsonpatch.JsonPatch;
import lombok.RequiredArgsConstructor;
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
 * This REST Controller handles HTTP PATCH requests for updating the representational state of Worker
 * resources. Each request to update the representational state of a Worker resource can correspond to
 * at most one integration event. Request payloads use the
 * <a href="http://jsonpatch.com/">JSON PATCH</a> format and media type.
 * <p>
 * A JSON Patch can contain multiple operations (e.g., add, remove, replace) for updating various
 * parts of a worker's representations. One or more JSON Patch operations can represent an integration
 * event. Therefore, the events can only be determined by inspecting the requested patch (e.g., a request
 * to change a worker's status from RUNNING to EXECUTED). This class is responsible to inspect requested
 * patches, identify events, and to route them to appropriate listeners.
 * <p>
 * For more details on JSON Patch, see: <a href="http://jsonpatch.com/">http://jsonpatch.com/</a>
 * For some sample HTTP requests, see the README.
 */
@RestController
@RequiredArgsConstructor
public class WorkerEventHttpDispatcher {

    private final Environment environment;

    private final WorkerFreeEventListenerHttpAdapter workerFreeEventListenerHttpAdapter;
    private final WorkerBusyEventListenerHttpAdapter workerBusyEventListenerHttpAdapter;
    private final WorkerFinishedEventListenerHttpAdapter workerFinishedEventListenerHttpAdapter;

    private final static String JSON_PATCH_MEDIA_TYPE = "application/worker-patch+json";

    /**
     * Handles HTTP PATCH requests with a JSON Patch payload. Routes the requests based on
     * the operations requested in the patch. In this implementation, one HTTP Patch request is
     * mapped to at most one domain event.
     *
     * @param workerId the local (i.e., implementation-specific) identifier of the worker to the patched;
     *                 this identifier is extracted from the worker's URI
     * @param payload  the requested patch for this worker
     * @return 200 OK and boolean true after processing the event; 404 Not Found if
     * the request URI does not match any worker; 400 Bad Request if the request is invalid
     */
    @PatchMapping(path = "/workers/{workerId}", consumes = {JSON_PATCH_MEDIA_TYPE})
    public ResponseEntity<Void> dispatchWorkerEvents(@PathVariable("workerId") String workerId,
                                                     @RequestBody JsonNode payload) {
        try {
            JsonPatch.fromJson(payload);

            WorkerJsonPatchRepresentation representation = new WorkerJsonPatchRepresentation(payload);
            Optional<Worker.Status> status = representation.extractFirstWorkerStatusChange();

            WorkerEventListener listener = null;

            if (status.isPresent()) {
                switch (status.get()) {
                    case FREE -> listener = workerFreeEventListenerHttpAdapter;
                    case BUSY -> listener = workerBusyEventListenerHttpAdapter;
                    case UNAVAILABLE -> listener = workerFinishedEventListenerHttpAdapter;
                }
            }

            if (listener == null) {
                // The HTTP PATCH request is valid, but the patch does not match any known event
                throw new UnknownEventException();
            }

            listener.handleWorkerEvent(workerId, payload);

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.LOCATION, environment.getProperty("baseuri")
                + "workers/" + workerId);
            return new ResponseEntity<>(responseHeaders, HttpStatus.OK);
        } catch (WorkerNotFoundError e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        } catch (IOException | RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
