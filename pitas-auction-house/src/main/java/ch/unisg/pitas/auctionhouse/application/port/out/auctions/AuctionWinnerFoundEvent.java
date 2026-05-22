package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.Bid;

/**
 * A domain event that models an auction was won.
 *
 * @param winningBid The winning bid
 */
public record AuctionWinnerFoundEvent(Bid winningBid, Auction auction) {
}
