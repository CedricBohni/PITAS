package ch.unisg.pitas.auctionhouse.adapter.in.messaging.http;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.ExecutedWorkerFromAuctionHouseJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.ExecutedWorkerFromAuctionHouseEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.ExecutedWorkerFromAuctionHouseEventHandler;
import ch.unisg.pitas.auctionhouse.domain.Auction;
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
 * Other Auctionhouse sends output to our job
 * This class handles the event and sends the received output form the external auction house to our internal scheduler to save the result in the jobList
 * <p>
 * Media Type: application/auctioned-job+json
 * Post auctions/<auctionId>/result
 * {
 * "auctionId": "UUID"
 * "outputData": "string"
 * <p>
 * }
 * <p>
 * response OK
 */
@RestController
@RequiredArgsConstructor
@Profile({"directory-websub", "crawl-websub", "http"})
public class ExecutedWorkerFromAuctionHouseEventListenerHttpAdapter {

    private static final Logger LOGGER = LogManager.getLogger(ExecutedWorkerFromAuctionHouseEventListenerHttpAdapter.class);

    private final ExecutedWorkerFromAuctionHouseEventHandler executedWorkerFromAuctionHouseEventHandler;

    @PostMapping(path = "/auctions/{auctionId}/result", consumes = ExecutedWorkerFromAuctionHouseJsonRepresentation.MEDIA_TYPE)
    public ResponseEntity<Void> resultsFromAuctionHouseEvent(
        @PathVariable("auctionId") String auctionId,
        @RequestBody ExecutedWorkerFromAuctionHouseJsonRepresentation payload
    ) {
        LOGGER.info("Received auction result event for auctionId '{}' via HTTP", auctionId);

        try {
            ExecutedWorkerFromAuctionHouseEvent executedWorkerFromAuctionHouseEvent = new ExecutedWorkerFromAuctionHouseEvent(
                new AuctionedJob.OutputData(payload.getOutputData()),
                new Auction.AuctionId(auctionId)
            );

            executedWorkerFromAuctionHouseEventHandler.handleExecutedJobEvent(executedWorkerFromAuctionHouseEvent);

            LOGGER.info("Successfully processed auction result event for auctionId '{}'", auctionId);
            return ResponseEntity.noContent().build();

        } catch (Exception e) {
            LOGGER.error("Error processing auction result event for auctionId '{}': {}", auctionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
