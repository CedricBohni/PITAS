package ch.unisg.pitas.workerpool.adapter.in.web;

import ch.unisg.pitas.workerpool.adapter.in.formats.WorkerJsonPatchRepresentation;
import ch.unisg.pitas.workerpool.application.port.in.StartWorkerCommand;
import ch.unisg.pitas.workerpool.application.port.in.StartWorkerUseCase;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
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


@RestController
@RequiredArgsConstructor
public class StartWorkerWebController {
    private static final Logger logger = LogManager.getLogger(StartWorkerWebController.class);

    @Autowired
    private Environment environment;

    private final StartWorkerUseCase startWorkerUseCase;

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
    @PatchMapping(path = "/startworker/{workerId}", consumes = {JSON_PATCH_MEDIA_TYPE})
    public ResponseEntity<Void> startWorker(@PathVariable("workerId") String workerId,
                                            @RequestBody JsonNode payload) {
        try {
            logger.info("Received start worker event: {}", payload);

            JsonPatch.fromJson(payload);

            WorkerJsonPatchRepresentation representation = new WorkerJsonPatchRepresentation(payload);
            Optional<Worker.InputData> inputData = representation.extractFirstInputDataAddition();
            Optional<String> schedulerId = representation.extractFirstSchedulerIdAddition();

            StartWorkerCommand workerStartCommand = new StartWorkerCommand(new Worker.WorkerId(workerId), inputData.orElse(null), schedulerId.orElse(null));

            logger.info("Start Worker Async");
            startWorkerUseCase.startWorker(workerStartCommand);
            logger.info("Send response");
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.LOCATION, environment.getProperty("baseuri")
                + "workers/" + workerId);

            return new ResponseEntity<>(responseHeaders, HttpStatus.OK);
        } catch (WorkerNotFoundError e) {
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
