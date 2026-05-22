package ch.unisg.pitas.auctionhouse.adapter.common.formats;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.Bid;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BidJsonRepresentation {

    public static final String MEDIA_TYPE = "application/bid+json";

    private String winCallback;

    public static Bid deserialize(String auctionId, String winCallback) throws JsonProcessingException {
        if (auctionId == null || winCallback == null) {
            throw new IllegalArgumentException("AuctionId and WinCallback cannot be null");
        }
        return new Bid(new Auction.AuctionId(auctionId), new Bid.WinnerCallbackUri(winCallback));
    }
}
