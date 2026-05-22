package ch.unisg.pitas.auctionhouse.application.port.out.credit;

import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;

public interface AddCreditPort {

    void addCredit(AuctionRegistry.Credit credit);
}
