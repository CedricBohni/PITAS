package ch.unisg.pitas.auctionhouse.adapter.in.messaging.http;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.PublishAuctionJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionLaunchedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionLaunchedEventHandler;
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

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Other Auctionhouse launched an auction -> check type and place bid
 * <p>
 * Http Post auctions/<jobType>
 * Media Type: application/new-auction+json
 * {
 * "auctionId": "UUID"
 * "bidCallback": "URL for placing bids" <a href="https://.../auctions/">...</a><auctionId>/bids
 * }
 * <p>
 * Response Ok
 */
@RestController
@RequiredArgsConstructor
@Profile({"http"})
public class AuctionLaunchedEventListenerHttpAdapter {

    private static final Logger LOGGER = LogManager.getLogger(AuctionLaunchedEventListenerHttpAdapter.class);

    private final AuctionLaunchedEventHandler auctionLaunchedEventHandler;

    @PostMapping(path = "/auctions/{jobType}", consumes = {PublishAuctionJsonRepresentation.MEDIA_TYPE})
    public ResponseEntity<Void> handleAuctionLaunchedEvent(
        @PathVariable("jobType") String jobType,
        @RequestBody PublishAuctionJsonRepresentation payload
    ) {
        LOGGER.info("Received auction launched event for job type '{}' via HTTP", jobType);

        try {

            AuctionLaunchedEvent auctionLaunchedEvent = new AuctionLaunchedEvent(
                new AuctionedJob.JobType(jobType),
                new Auction.CallbackUri(new URI(payload.getBidCallback())),
                new Auction.AuctionId(payload.getAuctionId())
            );

            auctionLaunchedEventHandler.handleEvent(auctionLaunchedEvent);

            LOGGER.info("Successfully processed auction launched event for auction ID '{}'", payload.getAuctionId());
            return new ResponseEntity<>(HttpStatus.OK);

        } catch (URISyntaxException e) {
            LOGGER.error("Invalid URI in payload: {}", payload.getBidCallback(), e);
            return ResponseEntity.badRequest().build();

        } catch (Exception e) {
            LOGGER.error("Unexpected error while processing auction launched event", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}
