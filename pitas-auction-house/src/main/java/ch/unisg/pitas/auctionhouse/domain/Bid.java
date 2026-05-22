package ch.unisg.pitas.auctionhouse.domain;

import lombok.Getter;

/**
 * Domain entity that models a bid.
 */
@Getter
public class Bid {
    // The identifier of the auction for which the bid is placed
    private final Auction.AuctionId auctionId;

    // URI that identifies the auction house of the bidder. Given a uniform, standard HTTP API for
    // auction houses, this URI can then be used as a base URI for interacting with the auction house
    // of the bidder.
    private final WinnerCallbackUri winCallbackUri;

    /**
     * Constructs a bid.
     *
     * @param auctionId       the identifier of the auction for which the bid is placed
     * @param auctionHouseUri the URI of the bidder's auction house
     */
    public Bid(Auction.AuctionId auctionId, WinnerCallbackUri auctionHouseUri) {
        this.auctionId = auctionId;
        this.winCallbackUri = auctionHouseUri;
    }

    /*
     * Definitions of Value Objects
     */
    public record WinnerCallbackUri(String value) {
    }

}
