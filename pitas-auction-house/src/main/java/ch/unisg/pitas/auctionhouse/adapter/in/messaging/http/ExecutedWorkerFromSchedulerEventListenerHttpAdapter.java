package ch.unisg.pitas.auctionhouse.adapter.in.messaging.http;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.ExecutedWorkerFromSchedulerJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.ExecutedWorkerFromSchedulerEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.ExecutedWorkerFromSchedulerEventHandler;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Scheduler notifies about completed Job from external job ->  send result to auctionhouse
 * Our internal worker finished an external job and our internal scheduler informs our internal auctionhouse about the finished job.
 * The event contains the outputData of the job. We send this to the auctionhouse provided in the callback URI of the external job.
 * HTTP Post:
 * {
 * JobID:
 * OriginalURI:
 * Output:
 * }
 */
@RestController
@RequiredArgsConstructor
public class ExecutedWorkerFromSchedulerEventListenerHttpAdapter {

    private static final Logger LOGGER = LogManager.getLogger(ExecutedWorkerFromSchedulerEventListenerHttpAdapter.class);

    private final ExecutedWorkerFromSchedulerEventHandler internalJobExecutedEventPortHandler;


    @PostMapping(path = "/auctions/result", consumes = ExecutedWorkerFromSchedulerJsonRepresentation.MEDIA_TYPE)
    public ResponseEntity<Void> handleJobExecutedEvent(@RequestBody ExecutedWorkerFromSchedulerJsonRepresentation payload) {
        LOGGER.info("Received outputData for auctionId {} via HTTP. Preparing to send to other auction house.", payload.getAuctionId());

        try {
            ExecutedWorkerFromSchedulerEvent jobExecutedInternEvent = new ExecutedWorkerFromSchedulerEvent(
                new Auction.AuctionId(payload.getAuctionId()),
                new AuctionedJob.OutputData(payload.getOutputData()),
                new Auction.CallbackUri(URI.create(payload.getResultCallback()))
            );

            internalJobExecutedEventPortHandler.handleExecutedJobEvent(jobExecutedInternEvent);
            LOGGER.info("Job executed event for auctionId {} successfully processed and sent.", payload.getAuctionId());

            return new ResponseEntity<>(HttpStatus.NO_CONTENT);

        } catch (Exception e) {
            LOGGER.error("Error processing job executed event for auctionId {}", payload.getAuctionId(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
