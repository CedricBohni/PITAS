package ch.unisg.pitas.workerpool.adapter.in.web;

import ch.unisg.pitas.workerpool.adapter.in.formats.WorkerJsonRepresentation;
import ch.unisg.pitas.workerpool.application.port.in.AddNewWorkerToWorkerListCommand;
import ch.unisg.pitas.workerpool.application.port.in.AddNewWorkerToWorkerListUseCase;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controller that handles HTTP requests for creating new workers. This controller implements the
 * {@link AddNewWorkerToWorkerListUseCase} use case using the {@link AddNewWorkerToWorkerListCommand}.
 * <p>
 * A new worker is created via an HTTP POST request to the /workers/ endpoint.
 * <p>
 * If the request is successful, the controller returns an HTTP 201 Created status code a Location header field that
 * points to the URI of the created worker.
 */

@RestController
@RequiredArgsConstructor
public class AddNewWorkerToWorkerListWebController {

    @Autowired
    private final AddNewWorkerToWorkerListUseCase addNewWorkerToWorkerListUseCase;

    @Autowired
    private Environment environment;

    @Autowired
    private WorkerList workerList;

    private static final Logger logger = LogManager.getLogger(AddNewWorkerToWorkerListWebController.class);

    /**
     * Adds a new worker to the worker pool.
     * A Command is created and then passed to the {@link AddNewWorkerToWorkerListUseCase} for processing.
     * <p>
     * This method handles HTTP POST requests to add a new worker to the worker pool.
     * The HTTP POST has:
     * the MEDIA_TYPE = "application/worker+json"
     * the body structure:
     * {
     * "workerName": String,
     * "workerType": String,
     * "workerServiceOriginalURI": String
     * }
     *
     * @param payload the worker details to be added, represented as a {@link WorkerJsonRepresentation}
     * @return a {@link ResponseEntity<Void>} containing the location header of the newly created scheduler worker
     */
    @PostMapping(path = "/workers/", consumes = {WorkerJsonRepresentation.MEDIA_TYPE})
    public ResponseEntity<Void> addNewWorkerToWorkerList(@RequestBody WorkerJsonRepresentation payload) {
        try {
            logger.info("Received request to add worker to worker-list");
            Worker.WorkerName workerName = new Worker.WorkerName(payload.getWorkerName());
            Worker.WorkerType workerType = new Worker.WorkerType(payload.getWorkerType());
            Worker.WorkerServiceOriginalURI workerServiceOriginalURI = new Worker.WorkerServiceOriginalURI(payload.getWorkerServiceOriginalURI());

            AddNewWorkerToWorkerListCommand command = new AddNewWorkerToWorkerListCommand(workerName,
                workerType, workerServiceOriginalURI);

            String workerId = addNewWorkerToWorkerListUseCase.addNewWorkerToWorkerList(workerList, command);

            HttpHeaders responseHeaders = new HttpHeaders();

            responseHeaders.add(HttpHeaders.LOCATION, environment.getProperty("baseuri")
                + "workers/" + workerId);

            logger.info("Added worker to worker-list");

            return new ResponseEntity<>(responseHeaders, HttpStatus.CREATED);
        } catch (ConstraintViolationException e) {
            logger.error(e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

}
