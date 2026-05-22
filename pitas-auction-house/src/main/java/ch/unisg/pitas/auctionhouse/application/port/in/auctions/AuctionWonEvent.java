package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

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
public class AuctionWonEvent extends SelfValidating<AuctionWonEvent> {

    @NotNull
    AuctionedJob auctionedJob;

    @NotNull
    String callback;

    public AuctionWonEvent(AuctionedJob auctionedJob, String callback) {
        this.auctionedJob = auctionedJob;
        this.callback = callback;
        this.validateSelf();
    }
}
