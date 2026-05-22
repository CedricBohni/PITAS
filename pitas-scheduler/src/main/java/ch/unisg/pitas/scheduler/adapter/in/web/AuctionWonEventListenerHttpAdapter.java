package ch.unisg.pitas.scheduler.adapter.in.web;


import ch.unisg.pitas.common.ConfigProperties;
import ch.unisg.pitas.common.format.JobJsonRepresentation;
import ch.unisg.pitas.scheduler.application.port.in.ForwardJobToJobListEvent;
import ch.unisg.pitas.scheduler.application.port.in.ForwardJobToJobListEventHandler;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Template for receiving a worker added event via HTTP.
 * Note: This class is only meant as a starting point. You should modify this class as you see fit!
 */
@RestController
@RequiredArgsConstructor
public class AuctionWonEventListenerHttpAdapter {
    private static final Logger LOGGER = LogManager.getLogger(AuctionWonEventListenerHttpAdapter.class);

    private final ConfigProperties config;


    private final ForwardJobToJobListEventHandler forwardJobToJobListEventHandler;

    /**
     * Forwards the Job to the joblist.
     * <p>
     * <p>
     * This method handles HTTP POST requests to add a new job to the job list.
     * The HTTP POST has:
     * the MEDIA_TYPE = "application/json"
     * the body structure:
     * {
     * "jobName": String,
     * "jobType": String,
     * "inputData": String,
     * "joblist": String,
     * "originalJobUri" : String,
     * "jobCredit": Integer
     * }
     *
     * @param payload the job details to be added, represented as a {@link JobJsonRepresentation}
     * @return a {@link ResponseEntity<Void>} containing the location header of the newly created scheduler job
     */
    @PostMapping(path = "/internal/auction/won", consumes = {JobJsonRepresentation.MEDIA_TYPE})
    public ResponseEntity<Void> handleAuctionWonEvent(@RequestBody JobJsonRepresentation payload) {
        LOGGER.info("Received auction won event via HTTP");

        //Forward this job to the jobList
        //System.out.println(payload.getOriginalJobUri());
        ForwardJobToJobListEvent event = new ForwardJobToJobListEvent(payload.getJobName(), payload.getJobType(), payload.getInputData(), payload.getJobCredit(), payload.getOriginalJobUri());

        forwardJobToJobListEventHandler.forwardJobToJobList(event);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
