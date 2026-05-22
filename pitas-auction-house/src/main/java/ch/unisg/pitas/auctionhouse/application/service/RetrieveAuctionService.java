package ch.unisg.pitas.auctionhouse.application.service;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.RetrieveAuctionQuery;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.RetrieveAuctionUseCase;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.RetrieveOpenAuctionsUseCase;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionNotFoundError;
import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

/**
 * Service that implements {@link RetrieveOpenAuctionsUseCase} to retrieve all auctions in this auction
 * house that are open for bids.
 */
@Service
public class RetrieveAuctionService implements RetrieveAuctionUseCase {

    private static final Logger LOGGER = LogManager.getLogger(RetrieveAuctionService.class);

    @Override
    public Auction retrieveAuction(RetrieveAuctionQuery query) throws AuctionNotFoundError {
        LOGGER.info("Attempting to retrieve auction with ID: {}", query.getAuctionId());

        return AuctionRegistry.getInstance().getAuctionById(query.getAuctionId());
    }
}
