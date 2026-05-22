package ch.unisg.pitas.auctionhouse.adapter.in.messaging.http;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.BidJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.BidPlacedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.BidPlacedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.AuctionNotFoundError;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Other Auctionhouse wants to place a bid for our auction -> save Bid for auction
 * <p>
 * Http PUT auctions/<auctionId>/bids
 * Media Type: application/bid+json
 * {
 * "winCallback": "callback to winner" <a href="https://.../auctions/">...</a><auctionId>/win
 * }
 * <p>
 * Response OK or 404 if auction not existing
 */
@RestController
@RequiredArgsConstructor
@Profile({"directory-websub", "crawl-websub", "http"})
public class BidPlacedEventListenerHttpAdapter {

    private static final Logger LOGGER = LogManager.getLogger(BidPlacedEventListenerHttpAdapter.class);

    private final BidPlacedEventHandler bidPlacedEventHandler;

    private final ConfigProperties config;

    @PutMapping(path = "/auctions/{auctionId}/bids", consumes = BidJsonRepresentation.MEDIA_TYPE)
    public ResponseEntity<Void> bidPlacedEvent(
        @PathVariable("auctionId") String auctionId,
        @RequestBody BidJsonRepresentation payload
    ) {
        LOGGER.info("Received bid placed event for auction {} via HTTP", auctionId);

        try {
            BidPlacedEvent event = new BidPlacedEvent(BidJsonRepresentation.deserialize(auctionId, payload.getWinCallback()));

            bidPlacedEventHandler.handleEvent(event);

            LOGGER.info("Bid successfully processed for auction '{}'", auctionId);

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.LOCATION, config.getAuctionHouseUri() + "auctions/" + auctionId);

            return new ResponseEntity<>(responseHeaders, HttpStatus.OK);

        } catch (JsonProcessingException e) {
            LOGGER.error("Invalid JSON payload for auction '{}': {}", auctionId, e.getMessage());
            return ResponseEntity.badRequest().build();

        } catch (AuctionNotFoundError e) {
            LOGGER.warn("Auction '{}' not found: {}", auctionId, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();

        } catch (Exception e) {
            LOGGER.error("Unexpected error while processing bid for auction '{}': {}", auctionId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}
