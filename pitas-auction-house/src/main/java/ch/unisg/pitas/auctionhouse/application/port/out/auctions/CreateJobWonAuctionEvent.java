package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;
import jakarta.validation.constraints.NotNull;

public record CreateJobWonAuctionEvent(@NotNull AuctionedJob auctionedJob, @NotNull String callback) {
}
