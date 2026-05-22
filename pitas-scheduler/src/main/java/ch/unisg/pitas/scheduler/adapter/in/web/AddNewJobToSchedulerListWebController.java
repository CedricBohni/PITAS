package ch.unisg.pitas.scheduler.adapter.in.web;

import ch.unisg.pitas.common.format.JobJsonRepresentation;
import ch.unisg.pitas.scheduler.application.port.in.AddNewJobToSchedulerListCommand;
import ch.unisg.pitas.scheduler.application.port.in.AddNewJobToSchedulerListUseCase;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controller that handles HTTP requests for creating new schedulers for new jobs. This controller implements the
 * {@link AddNewJobToSchedulerListUseCase} use case using the {@link AddNewJobToSchedulerListCommand}.
 * <p>
 * A new scheduler is created via an HTTP POST request to the /rooster/newjob/ endpoint.
 * The creation of a new scheduler will then also start the search and assignment of a worker from the worker-pool
 * <p>
 * If the request is successful, the controller returns an HTTP 201 Created status code a Location header field that
 * points to the URI of the created Scheduler.
 */

@RestController
@RequiredArgsConstructor
public class AddNewJobToSchedulerListWebController {

    @Autowired
    private final AddNewJobToSchedulerListUseCase addNewJobToSchedulerListUseCase;

    @Autowired
    private Environment environment;

    @Autowired
    private SchedulerList schedulerList;

    private static final Logger logger = LogManager.getLogger(AddNewJobToSchedulerListWebController.class);

    /**
     * Adds a new job to the scheduler list.
     * A Command is created and then passed to the {@link AddNewJobToSchedulerListUseCase} for processing.
     * <p>
     * This method handles HTTP POST requests to add a new job to the scheduler list.
     * The HTTP POST has:
     * the MEDIA_TYPE = "application/json"
     * the body structure:
     * {
     * "jobLocation": String,
     * "jobType": String,
     * "inputData": String,
     * "joblist": String
     * }
     *
     * @param payload the job details to be added, represented as a {@link JobJsonRepresentation}
     * @return a {@link ResponseEntity<Void>} containing the location header of the newly created scheduler job
     */
    @Async
    @PostMapping(path = "/internal/job/", consumes = {JobJsonRepresentation.MEDIA_TYPE})
    public ResponseEntity<Void> addNewJobToSchedulerList(@RequestBody JobJsonRepresentation payload) {
        try {

            AddNewJobToSchedulerListCommand command = getAddNewJobToSchedulerCommand(payload);

            logger.info("Received New Job Event: {}", command.getSchedulerJobLocation());

            Scheduler.SchedulerId schedulerId = addNewJobToSchedulerListUseCase.addNewJobToSchedulerList(schedulerList, command);

            HttpHeaders responseHeaders = new HttpHeaders();

            responseHeaders.add(HttpHeaders.LOCATION, environment.getProperty("baseuri")
                + "scheduler/" + schedulerId.getValue());

            return new ResponseEntity<>(responseHeaders, HttpStatus.CREATED);
        } catch (ConstraintViolationException e) {
            logger.error(e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    /**
     * Creates a command out of the payload
     *
     * @param payload the JobJsonRepresentation of the POST request
     * @return AddNewJobToSchedulerCommand containing the Job URI, Type and possible Input data
     */
    private static AddNewJobToSchedulerListCommand getAddNewJobToSchedulerCommand(JobJsonRepresentation payload) {

        Scheduler.SchedulerJobLocation schedulerJobLocation = new Scheduler.SchedulerJobLocation(payload.getJobLocation());
        Scheduler.SchedulerType schedulerType = new Scheduler.SchedulerType(payload.getJobType());

        Scheduler.SchedulerInputData jobInputData =
            (payload.getInputData() == null) ? null : new Scheduler.SchedulerInputData(payload.getInputData());

        Scheduler.Callback callback =
            (payload.getOriginalJobUri() == null) ? null : new Scheduler.Callback(payload.getOriginalJobUri());

        return new AddNewJobToSchedulerListCommand(schedulerJobLocation, schedulerType,
            jobInputData, callback);
    }

}
