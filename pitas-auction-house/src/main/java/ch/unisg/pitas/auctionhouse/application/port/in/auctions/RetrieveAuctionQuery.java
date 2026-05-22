package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

/**
 * Query used to retrieve an auction.
 */
@Value
@EqualsAndHashCode(callSuper = false)
public class RetrieveAuctionQuery extends SelfValidating<RetrieveAuctionQuery> {

    @NotNull
    Auction.AuctionId auctionId;

    public RetrieveAuctionQuery(Auction.AuctionId auctionId) {
        this.auctionId = auctionId;
        this.validateSelf();
    }
}
