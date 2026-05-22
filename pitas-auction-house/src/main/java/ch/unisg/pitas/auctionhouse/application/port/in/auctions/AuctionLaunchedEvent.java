package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;
import ch.unisg.pitas.common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

/**
 * Event that notifies this auction house that an auction was started by another auction house.
 */
@Value
@EqualsAndHashCode(callSuper = false)
public class AuctionLaunchedEvent extends SelfValidating<AuctionLaunchedEvent> {

    @NotNull
    Auction.AuctionId auctionId;

    @NotNull
    AuctionedJob.JobType jobType;

    Auction.CallbackUri bidCallback;

    public AuctionLaunchedEvent(AuctionedJob.JobType jobType, Auction.CallbackUri bidCallback, Auction.AuctionId auctionId) {
        this.jobType = jobType;
        this.bidCallback = bidCallback;
        this.auctionId = auctionId;
        this.validateSelf();
    }
}
