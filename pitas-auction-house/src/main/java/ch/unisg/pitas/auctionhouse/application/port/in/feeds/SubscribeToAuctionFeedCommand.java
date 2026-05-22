package ch.unisg.pitas.auctionhouse.application.port.in.feeds;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

/**
 * Command for subscribing to auction feeds discovered via the Auction House Resource Directory
 */
@Value
@EqualsAndHashCode(callSuper = false)
public class SubscribeToAuctionFeedCommand extends SelfValidating<SubscribeToAuctionFeedCommand> {

    @NotNull
    Auction.AuctionFeedId feedId;

    public SubscribeToAuctionFeedCommand(Auction.AuctionFeedId feedId) {
        this.feedId = feedId;
        this.validateSelf();
    }
}
