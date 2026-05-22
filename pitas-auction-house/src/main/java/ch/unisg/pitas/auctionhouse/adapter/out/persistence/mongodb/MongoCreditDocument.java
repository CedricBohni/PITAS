package ch.unisg.pitas.auctionhouse.adapter.out.persistence.mongodb;

import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "credits")
public class MongoCreditDocument {

    @Id
    private String id;

    private int value;

    public MongoCreditDocument(int value) {
        id = AuctionRegistry.CREDIT_DOCUMENT_ID;
        this.value = value;
    }

}
