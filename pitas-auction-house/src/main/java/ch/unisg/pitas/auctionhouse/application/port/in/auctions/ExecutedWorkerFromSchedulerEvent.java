package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;
import ch.unisg.pitas.common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = false)
public class ExecutedWorkerFromSchedulerEvent extends SelfValidating<AuctionLaunchedEvent> {

    @NotNull
    Auction.AuctionId auctionId;

    @NotNull
    AuctionedJob.OutputData output;

    @NotNull
    Auction.CallbackUri resultCallback;

    public ExecutedWorkerFromSchedulerEvent(Auction.AuctionId auctionId, AuctionedJob.OutputData output, Auction.CallbackUri resultCallback) {
        this.output = output;
        this.auctionId = auctionId;
        this.resultCallback = resultCallback;
        this.validateSelf();
    }
}
