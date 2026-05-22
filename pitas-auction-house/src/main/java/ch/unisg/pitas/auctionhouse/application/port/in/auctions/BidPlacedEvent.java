package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.domain.Bid;
import ch.unisg.pitas.common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = false)
public class BidPlacedEvent extends SelfValidating<BidPlacedEvent> {

    @NotNull
    Bid bid;

    public BidPlacedEvent(Bid bid) {
        this.bid = bid;
        this.validateSelf();
    }
}
