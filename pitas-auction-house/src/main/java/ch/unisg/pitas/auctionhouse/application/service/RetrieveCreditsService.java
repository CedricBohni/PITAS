package ch.unisg.pitas.auctionhouse.application.service;

import ch.unisg.pitas.auctionhouse.application.port.in.credits.RetrieveCreditsQuery;
import ch.unisg.pitas.auctionhouse.application.port.in.credits.RetrieveCreditsUseCase;
import ch.unisg.pitas.auctionhouse.application.port.out.credit.LoadCreditPort;
import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
import ch.unisg.pitas.auctionhouse.domain.CreditNotFoundError;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RetrieveCreditsService implements RetrieveCreditsUseCase {

    private static final Logger LOGGER = LogManager.getLogger(RetrieveCreditsService.class);

    @Autowired
    LoadCreditPort loadCreditPort;

    @Override
    public Integer retrieveCredits(RetrieveCreditsQuery query) {
        LOGGER.info("Attempting to retrieve credits for query: {}", query);

        AuctionRegistry.Credit credit;
        AuctionRegistry auctionRegistry = AuctionRegistry.getInstance();

        try {
            LOGGER.debug("Fetching credit balance from AuctionRegistry.");
            credit = auctionRegistry.getCreditBalance();
            LOGGER.info("Credit balance successfully retrieved from AuctionRegistry: {}", credit.value());
        } catch (CreditNotFoundError e) {
            LOGGER.warn("Credit not found in AuctionRegistry. Attempting to load from LoadCreditPort.");

            try {
                credit = loadCreditPort.loadCredit();
                LOGGER.info("Credit successfully loaded from LoadCreditPort: {}", credit.value());

                auctionRegistry.setCreditBalance(credit);
                LOGGER.debug("Credit balance updated in AuctionRegistry.");
            } catch (CreditNotFoundError ex) {
                LOGGER.error("Credit not found in LoadCreditPort. Returning default value: 0.");
                return 0;
            }
        }

        return credit.value();
    }
}
