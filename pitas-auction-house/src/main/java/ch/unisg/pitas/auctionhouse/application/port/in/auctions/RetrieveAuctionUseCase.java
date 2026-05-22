package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionNotFoundError;

public interface RetrieveAuctionUseCase {

    Auction retrieveAuction(RetrieveAuctionQuery query) throws AuctionNotFoundError;
}
