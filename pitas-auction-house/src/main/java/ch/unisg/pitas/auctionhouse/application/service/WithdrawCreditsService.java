package ch.unisg.pitas.auctionhouse.application.service;

import ch.unisg.pitas.auctionhouse.application.port.in.credits.UpdateCreditsCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.credits.WithdrawCreditsUseCase;
import ch.unisg.pitas.auctionhouse.application.port.out.credit.LoadCreditPort;
import ch.unisg.pitas.auctionhouse.application.port.out.credit.UpdateCreditPort;
import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
import ch.unisg.pitas.auctionhouse.domain.CreditNotFoundError;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WithdrawCreditsService implements WithdrawCreditsUseCase {

    private static final Logger LOGGER = LogManager.getLogger(WithdrawCreditsService.class);

    @Autowired
    LoadCreditPort loadCreditPort;

    @Autowired
    UpdateCreditPort updateCreditPort;

    @Override
    public void updateCredits(UpdateCreditsCommand command) throws NotEnoughBalanceError {
        LOGGER.info("Attempting to withdraw {} credits", command.getAmount());
        AuctionRegistry auctionRegistry = AuctionRegistry.getInstance();

        try {
            auctionRegistry.getCreditBalance();
        } catch (CreditNotFoundError e) {
            try {
                AuctionRegistry.Credit credit = loadCreditPort.loadCredit();
                auctionRegistry.setCreditBalance(credit);
            } catch (CreditNotFoundError ex) {
                LOGGER.error("Failed to load credit balance from the external source.");
                throw new NotEnoughBalanceError("No credit balance found and could not be initialized.");
            }
        }

        LOGGER.info("Existing credit balance found. Proceeding with withdrawal.");

        try {
            boolean isBalanceChanged = auctionRegistry.withdrawCredit(command.getAmount());
            if (isBalanceChanged) {
                updateCreditPort.updateCredit(auctionRegistry.getCreditBalance());
                LOGGER.info("Successfully withdrew {} credits and updated balance.", command.getAmount());
            } else {
                LOGGER.warn("Withdrawal failed due to insufficient balance.");
                throw new NotEnoughBalanceError("Insufficient balance to withdraw the requested amount.");
            }
        } catch (CreditNotFoundError e) {
            LOGGER.error("Failed to update credits after withdrawal.", e);
            throw new RuntimeException("Unexpected error: Credit not found after withdrawal operation.", e);
        }
    }
}
