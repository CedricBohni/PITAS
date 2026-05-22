package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;

import java.util.Collection;

public interface RetrieveOpenAuctionsUseCase {

    Collection<Auction> retrieveAuctions(RetrieveOpenAuctionsQuery query);
}
