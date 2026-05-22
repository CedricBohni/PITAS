package ch.unisg.pitas.workerpool.adapter.in.web;

import ch.unisg.pitas.workerpool.adapter.in.formats.WorkerJsonRepresentation;
import ch.unisg.pitas.workerpool.application.port.in.RetrieveWorkerByStatusAndTypeFromWorkerListQuery;
import ch.unisg.pitas.workerpool.application.port.in.RetrieveWorkerFromWorkerListQuery;
import ch.unisg.pitas.workerpool.application.port.in.RetrieveWorkerFromWorkerListUseCase;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controller that handles HTTP GET requests for retrieving workers. This controller implements the
 * {@link RetrieveWorkerFromWorkerListUseCase} use case using the {@link RetrieveWorkerFromWorkerListQuery}
 * query.
 */
@RestController
@RequiredArgsConstructor
public class RetrieveWorkerFromWorkerListWebController {

    private static final Logger logger = LogManager.getLogger(RetrieveWorkerFromWorkerListWebController.class);

    @Autowired
    private WorkerList workerList;

    private final RetrieveWorkerFromWorkerListUseCase retrieveWorkerFromWorkerListUseCase;

    /**
     * Retrieves a representation of worker. Returns HTTP 200 OK if the request is successful. The body of the request
     * contains a JSON-based representation with the "application/worker+json" media type defined for this
     * project. This custom media type allows to capture the semantics of our JSON representations for
     * workers.
     *
     * @param workerId the local identifier of the requested worker (extracted from the worker's URI)
     * @return a representation of the worker if the worker exists
     */
    @GetMapping(path = "/workers/{workerId}")
    public ResponseEntity<String> retrieveWorkerFromWorkerList(@PathVariable("workerId") String workerId) {
        RetrieveWorkerFromWorkerListQuery query = new RetrieveWorkerFromWorkerListQuery(new Worker.WorkerId(workerId));
        try {
            Worker retrievedWorker = retrieveWorkerFromWorkerListUseCase.retrieveWorkerFromWorkerList(workerList, query);
            String workerRepresentation = WorkerJsonRepresentation.serialize(retrievedWorker);

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.CONTENT_TYPE, WorkerJsonRepresentation.MEDIA_TYPE);

            return new ResponseEntity<>(workerRepresentation, responseHeaders, HttpStatus.OK);
        } catch (WorkerNotFoundError te) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    /**
     * Retrieves a representation of worker. Returns HTTP 200 OK if the request is successful. The body of the request
     * This method allows to request a worker of a specific type with a specific status
     *
     * @param type   the type of the requested worker
     * @param status the status of the requested worker
     * @return a representation of the worker if a matching worker exist
     */
    @GetMapping(path = "/workerby/")
    public ResponseEntity<String> retrieveWorkerFromWorkerListByStatusAndType(@RequestParam String type, @RequestParam String status) {
        logger.info("Received request to find worker by status {} and type {}", status, type);

        try {
            RetrieveWorkerByStatusAndTypeFromWorkerListQuery query = new RetrieveWorkerByStatusAndTypeFromWorkerListQuery(new Worker.WorkerStatus(Worker.Status.valueOf(status)), new Worker.WorkerType(type));

            Worker retrievedWorker = retrieveWorkerFromWorkerListUseCase.retrieveWorkerByTypeAndStatusFromWorkerList(workerList, query);

            String workerRepresentation = WorkerJsonRepresentation.serialize(retrievedWorker);


            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.CONTENT_TYPE, WorkerJsonRepresentation.MEDIA_TYPE);

            logger.info("Matching worker found: {}", workerRepresentation);

            return new ResponseEntity<>(workerRepresentation, responseHeaders, HttpStatus.OK);
        } catch (WorkerNotFoundError e) {
            logger.info("Worker not found");
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (JsonProcessingException e) {
            logger.error(e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}
