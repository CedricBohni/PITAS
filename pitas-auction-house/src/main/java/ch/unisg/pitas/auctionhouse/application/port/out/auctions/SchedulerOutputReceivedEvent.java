package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;

public record SchedulerOutputReceivedEvent(Auction.AuctionId auctionId, AuctionedJob.OutputData outputData,
                                           Auction.CallbackUri resultCallback) {
}
