package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.domain.AuctionNotFoundError;

public interface BidPlacedEventHandler {

    void handleEvent(BidPlacedEvent event) throws AuctionNotFoundError;
}
