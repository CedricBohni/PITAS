package ch.unisg.pitas.auctionhouse.application.port.in.feeds;

import ch.unisg.pitas.common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

import java.net.URI;

@Value
@EqualsAndHashCode(callSuper = false)
public class SubscribeToAuctionFeedCrawlerCommand extends SelfValidating<SubscribeToAuctionFeedCrawlerCommand> {

    URI seedURL;

    @NotNull
    String category;

    public SubscribeToAuctionFeedCrawlerCommand(URI seedURL, String category) {
        this.seedURL = seedURL;
        this.category = category;
        this.validateSelf();
    }
}
