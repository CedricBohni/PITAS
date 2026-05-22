package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.application.service.NotEnoughBalanceError;
import ch.unisg.pitas.auctionhouse.domain.Auction;

public interface LaunchAuctionUseCase {

    Auction.AuctionId launchAuction(LaunchAuctionCommand command) throws NotEnoughBalanceError;
}
