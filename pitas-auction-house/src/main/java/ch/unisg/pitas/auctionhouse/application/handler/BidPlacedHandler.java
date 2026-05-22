package ch.unisg.pitas.auctionhouse.application.handler;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.BidPlacedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.BidPlacedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.AuctionNotFoundError;
import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

@Component
public class BidPlacedHandler implements BidPlacedEventHandler {

    private static final Logger LOGGER = LogManager.getLogger(BidPlacedHandler.class);

    /**
     * Handles an auction started event and bids in all auctions for jobs of known types.
     *
     * @param event the auction started domain event
     */
    @Override
    public void handleEvent(BidPlacedEvent event) throws AuctionNotFoundError {

        LOGGER.info("Received bid for Auction ID: {} with callback URI: {}", event.getBid().getAuctionId().value(), event.getBid().getWinCallbackUri().value());

        boolean isBidSuccessful = AuctionRegistry.getInstance().placeBid(event.getBid());

        if (!isBidSuccessful) {
            LOGGER.error("Failed to place bid for Auction ID: {}. Auction not found.", event.getBid().getAuctionId().value());
            throw new AuctionNotFoundError();
        }

        LOGGER.info("Successfully placed bid for Auction ID: {}", event.getBid().getAuctionId().value());

    }
}
