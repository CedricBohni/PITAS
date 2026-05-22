package ch.unisg.pitas.auctionhouse.adapter.in.messaging.http;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.AuctionWinnerJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.handler.AuctionWonHandler;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionWonEvent;
import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * We won a Bid-> -> Forward the received information about the job to our internal scheduler Create new Job at scheduler
 * <p>
 * Http PUT auctions/<auctionId>/win
 * Media Type: application/auctioned-job+json
 * {
 * "JobId": "UUID"
 * "jobName": "Sting"
 * "jobType": "string"
 * "inputData": "optional string"
 * "credits": "integer"
 * "resultCallback": "callback to winner" <a href="https://.../auctions/">...</a><auctionId>/result
 * }
 * <p>
 * Response OK
 */
@RestController
@RequiredArgsConstructor
@Profile({"directory-websub", "crawl-websub", "http"})
public class WinnerAnnouncedEventListenerHttpAdapter {

    private static final Logger LOGGER = LogManager.getLogger(WinnerAnnouncedEventListenerHttpAdapter.class);

    private final AuctionWonHandler auctionWonHandler;

    @PostMapping(path = "/auctions/{auctionId}/win", consumes = AuctionWinnerJsonRepresentation.MEDIA_TYPE)
    public ResponseEntity<Void> handleWinnerAnnounceEvent(
        @PathVariable("auctionId") String auctionId,
        @RequestBody AuctionWinnerJsonRepresentation payload
    ) {
        LOGGER.info("Received winner announced event for auctionId {} via HTTP", auctionId);

        try {
            AuctionedJob auctionedJob = new AuctionedJob(
                new AuctionedJob.JobId(payload.getJobId()),
                new AuctionedJob.JobName(payload.getJobName()),
                new AuctionedJob.JobType(payload.getJobType()),
                new AuctionedJob.JobCredit(payload.getCredits()),
                new AuctionedJob.InputData(payload.getInputData())
            );

            AuctionWonEvent auctionWonEvent = new AuctionWonEvent(auctionedJob, payload.getResultCallback());

            auctionWonHandler.handleAuctionWonEvent(auctionWonEvent);
            LOGGER.info("Successfully processed winner announced event for auctionId {}", auctionId);

            return new ResponseEntity<>(HttpStatus.NO_CONTENT);

        } catch (Exception e) {
            LOGGER.error("Error processing winner announced event for auctionId {}", auctionId, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
