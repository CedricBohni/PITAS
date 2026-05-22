package ch.unisg.pitas.auctionhouse.application.port.out.feeds;

import ch.unisg.pitas.auctionhouse.domain.Auction;

import java.util.List;

/**
 * Port for subscribing to an auction feed
 */
public interface SubscribeToAuctionFeedPort {

    List<String> subscribeToFeed(Auction.AuctionFeedId feedId, String category);
}
