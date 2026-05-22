package ch.unisg.pitas.auctionhouse.application.service;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.RetrieveOpenAuctionsQuery;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.RetrieveOpenAuctionsUseCase;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
 * Service that implements {@link RetrieveOpenAuctionsUseCase} to retrieve all auctions in this auction
 * house that are open for bids.
 */
@Service
public class RetrieveOpenAuctionsService implements RetrieveOpenAuctionsUseCase {

    private static final Logger LOGGER = LogManager.getLogger(RetrieveOpenAuctionsService.class);


    @Override
    public Collection<Auction> retrieveAuctions(RetrieveOpenAuctionsQuery query) {
        LOGGER.info("Retrieving open auctions for query");

        return AuctionRegistry.getInstance().getOpenAuctions();
    }
}
