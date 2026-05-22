package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;

/**
 * A domain event that models an auction has started.
 */

public record AuctionStartedEvent(Auction auction) {
}
