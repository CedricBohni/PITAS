package ch.unisg.pitas.auctionhouse.application.port.out.bids;

import ch.unisg.pitas.auctionhouse.domain.Auction;

/**
 * Port for placing a bid in an auction
 */
public interface PlaceBidForAuctionPort {

    void placeBid(Auction.AuctionId auctionId, Auction.CallbackUri bidCallback);
}
