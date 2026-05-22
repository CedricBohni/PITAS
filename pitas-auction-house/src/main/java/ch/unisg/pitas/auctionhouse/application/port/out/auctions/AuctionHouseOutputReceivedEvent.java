package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;

public record AuctionHouseOutputReceivedEvent(Auction.AuctionId auctionId, AuctionedJob.OutputData outputData) {
}
