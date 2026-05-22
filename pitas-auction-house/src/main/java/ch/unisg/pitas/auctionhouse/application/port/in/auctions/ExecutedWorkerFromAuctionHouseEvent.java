package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;
import ch.unisg.pitas.common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = false)
public class ExecutedWorkerFromAuctionHouseEvent extends SelfValidating<AuctionLaunchedEvent> {

    @NotNull
    Auction.AuctionId auctionId;

    @NotNull
    AuctionedJob.OutputData output;

    public ExecutedWorkerFromAuctionHouseEvent(AuctionedJob.OutputData output, Auction.AuctionId auctionId) {
        this.output = output;
        this.auctionId = auctionId;
        this.validateSelf();
    }
}
