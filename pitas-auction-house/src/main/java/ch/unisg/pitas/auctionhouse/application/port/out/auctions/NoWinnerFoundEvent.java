package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;

public record NoWinnerFoundEvent(AuctionedJob.JobId jobId) {
}

