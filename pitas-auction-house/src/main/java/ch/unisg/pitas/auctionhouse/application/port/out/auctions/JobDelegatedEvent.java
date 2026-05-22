package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;

public record JobDelegatedEvent(Auction.AuctionId auctionId, String workerId) {
}
