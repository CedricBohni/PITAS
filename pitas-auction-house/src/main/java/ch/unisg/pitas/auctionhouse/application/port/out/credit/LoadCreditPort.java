package ch.unisg.pitas.auctionhouse.application.port.out.credit;

import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
import ch.unisg.pitas.auctionhouse.domain.CreditNotFoundError;

public interface LoadCreditPort {

    AuctionRegistry.Credit loadCredit() throws CreditNotFoundError;
}
