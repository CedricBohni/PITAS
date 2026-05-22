package ch.unisg.pitas.auctionhouse.application.port.in.feeds;

import ch.unisg.pitas.auctionhouse.application.port.out.OutputPortError;

public interface SubscribeToAuctionFeedDirectoryUseCase {

    void subscribeToDirectory(SubscribeToAuctionFeedDirectoryCommand command) throws OutputPortError;
}
