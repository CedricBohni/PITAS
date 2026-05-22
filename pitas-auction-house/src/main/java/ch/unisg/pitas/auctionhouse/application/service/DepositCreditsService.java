package ch.unisg.pitas.auctionhouse.application.service;

import ch.unisg.pitas.auctionhouse.application.port.in.credits.DepositCreditsUseCase;
import ch.unisg.pitas.auctionhouse.application.port.in.credits.UpdateCreditsCommand;
import ch.unisg.pitas.auctionhouse.application.port.out.credit.AddCreditPort;
import ch.unisg.pitas.auctionhouse.application.port.out.credit.LoadCreditPort;
import ch.unisg.pitas.auctionhouse.application.port.out.credit.UpdateCreditPort;
import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
import ch.unisg.pitas.auctionhouse.domain.CreditNotFoundError;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DepositCreditsService implements DepositCreditsUseCase {

    private static final Logger LOGGER = LogManager.getLogger(DepositCreditsService.class);

    @Autowired
    LoadCreditPort loadCreditPort;

    @Autowired
    AddCreditPort addCreditPort;

    @Autowired
    UpdateCreditPort updateCreditPort;

    @Override
    public void updateCredits(UpdateCreditsCommand command) throws NotEnoughBalanceError {
        LOGGER.info("Attempting to deposit {} credits", command.getAmount());
        AuctionRegistry auctionRegistry = AuctionRegistry.getInstance();

        try {
            auctionRegistry.getCreditBalance();
        } catch (CreditNotFoundError e) {
            try {
                AuctionRegistry.Credit credit = loadCreditPort.loadCredit();
                auctionRegistry.setCreditBalance(credit);

            } catch (CreditNotFoundError ex) {
                LOGGER.warn("Credit balance missing; transitioning to initialization logic.");

                AuctionRegistry.Credit credit = new AuctionRegistry.Credit(command.getAmount());
                auctionRegistry.setCreditBalance(credit);
                addCreditPort.addCredit(credit);

                LOGGER.info("Successfully initial deposited {} credits and updated balance.", command.getAmount());
                return;
            }
        }

        LOGGER.info("Existing credit balance found. Attempting to deposit credits.");

        try {
            boolean isBalanceChanged = auctionRegistry.depositCredit(command.getAmount());
            if (isBalanceChanged) {
                updateCreditPort.updateCredit(auctionRegistry.getCreditBalance());
                LOGGER.info("Successfully deposited {} credits and updated balance.", command.getAmount());
            } else {
                LOGGER.warn("Deposit attempted but no changes detected for amount: {}", command.getAmount());
            }
        } catch (CreditNotFoundError e) {
            LOGGER.error("Failed to update existing credits.");
            throw new RuntimeException("Failed to update credit after deposit.", e);
        }
    }
}
