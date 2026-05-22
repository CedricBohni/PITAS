package ch.unisg.pitas.auctionhouse.application.port.in.feeds;

import ch.unisg.pitas.common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

import java.net.URI;

/**
 * Command for subscribing to auction feeds discovered via the Auction House Resource Directory
 */
@Value
@EqualsAndHashCode(callSuper = false)
public class SubscribeToAuctionFeedDirectoryCommand extends SelfValidating<SubscribeToAuctionFeedDirectoryCommand> {

    @NotNull
    URI feedId;

    public SubscribeToAuctionFeedDirectoryCommand(URI feedId) {
        this.feedId = feedId;
        this.validateSelf();
    }
}
