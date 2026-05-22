package ch.unisg.pitas.auctionhouse.adapter.in.web;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.AuctionJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.RetrieveAuctionQuery;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.RetrieveAuctionUseCase;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionNotFoundError;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller that handles HTTP requests for retrieving an auction hosted by this auction house.
 * This controller implements the {@link RetrieveAuctionUseCase} use case using the
 * {@link RetrieveAuctionQuery}.
 */
@RestController
@RequiredArgsConstructor
public class RetrieveAuctionWebController {

    private static final Logger LOGGER = LogManager.getLogger(RetrieveAuctionWebController.class);

    private final RetrieveAuctionUseCase retrieveAuctionUseCase;

    /**
     * Handles HTTP GET requests to retrieve an auction by its identifier. Note: you are free to
     * modify this handler as you see fit to reflect the discussions for the uniform HTTP API for the
     * auction house. You should also ensure that this handler has the exact behavior you would expect
     * from the defined uniform HTTP API (status codes, returned payload, HTTP headers, etc.).
     *
     * @return a representation of the auction (if found)
     */
    @GetMapping(path = "/auctions/{auctionId}")
    public ResponseEntity<String> retrieveAuction(@PathVariable("auctionId") String auctionId) {
        try {

            Auction auction = retrieveAuctionUseCase.retrieveAuction(
                new RetrieveAuctionQuery(new Auction.AuctionId(auctionId))
            );

            String representation = AuctionJsonRepresentation.serialize(auction);

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.CONTENT_TYPE, AuctionJsonRepresentation.MEDIA_TYPE);

            return new ResponseEntity<>(representation, responseHeaders, HttpStatus.OK);

        } catch (AuctionNotFoundError e) {
            LOGGER.warn("Auction with ID {} not found.", auctionId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Auction with ID " + auctionId + " not found.");
        } catch (JsonProcessingException e) {
            LOGGER.error("Error serializing auction with ID {}: {}", auctionId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error processing the auction data: " + e.getMessage());
        } catch (Exception e) {
            LOGGER.error("Unexpected error while retrieving auction with ID {}: {}", auctionId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Unexpected error occurred: " + e.getMessage());
        }
    }
}
