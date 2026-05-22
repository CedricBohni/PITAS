package ch.unisg.pitas.auctionhouse.adapter.out.persistence.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CreditRepository extends MongoRepository<MongoCreditDocument, String> {

    Optional<MongoCreditDocument> findById(String id);

}
