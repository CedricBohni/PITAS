package ch.unisg.pitas.auctionhouse.application.port.in.credits;

import ch.unisg.pitas.auctionhouse.application.service.NotEnoughBalanceError;

public interface DepositCreditsUseCase {

    void updateCredits(UpdateCreditsCommand command) throws NotEnoughBalanceError;
}
