package ch.unisg.pitas.auctionhouse.adapter.out.persistence.mongodb;

import ch.unisg.pitas.auctionhouse.application.port.out.credit.AddCreditPort;
import ch.unisg.pitas.auctionhouse.application.port.out.credit.LoadCreditPort;
import ch.unisg.pitas.auctionhouse.application.port.out.credit.UpdateCreditPort;
import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
import ch.unisg.pitas.auctionhouse.domain.CreditNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CreditPersistenceAdapter implements
    AddCreditPort,
    UpdateCreditPort,
    LoadCreditPort {
    private final CreditRepository creditRepository;

    private final CreditMapper creditMapper;

    @Override
    public void addCredit(AuctionRegistry.Credit credit) {
        MongoCreditDocument mongoCredit = creditMapper.mapToMongoDocument(credit);
        creditRepository.insert(mongoCredit);
    }

    @Override
    public void updateCredit(AuctionRegistry.Credit credit) {
        MongoCreditDocument mongoCredit = creditMapper.mapToMongoDocument(credit);
        creditRepository.save(mongoCredit);
    }

    @Override
    public AuctionRegistry.Credit loadCredit() throws CreditNotFoundError {
        Optional<MongoCreditDocument> mongoCreditOptional = creditRepository.findById("default");
        if (mongoCreditOptional.isEmpty()) {
            throw new CreditNotFoundError();
        }
        return creditMapper.mapToDomainEntity(mongoCreditOptional.get());
    }
}
