package ch.unisg.pitas.auctionhouse.adapter.out.persistence.mongodb;

import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
import org.springframework.stereotype.Component;

@Component
class CreditMapper {

    AuctionRegistry.Credit mapToDomainEntity(MongoCreditDocument mongoCredit) {
        return new AuctionRegistry.Credit(mongoCredit.getValue());
    }

    MongoCreditDocument mapToMongoDocument(AuctionRegistry.Credit credit) {
        return new MongoCreditDocument(credit.value());
    }
}
