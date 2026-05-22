package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;
import ch.unisg.pitas.common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

/**
 * Command for launching an auction in this auction house.
 */

@Value
@EqualsAndHashCode(callSuper = false)
public class LaunchAuctionCommand extends SelfValidating<LaunchAuctionCommand> {

    @NotNull
    AuctionedJob auctionedJob;

    Auction.AuctionDeadline deadline;

    /**
     * Constructs the launch auction command.
     *
     * @param auctionedJob the URI of the auctioned job
     * @param deadline     the deadline by which the auction should receive bids (can be null if none)
     */
    public LaunchAuctionCommand(AuctionedJob auctionedJob, Auction.AuctionDeadline deadline) {
        this.auctionedJob = auctionedJob;
        this.deadline = deadline;

        this.validateSelf();
    }
}
