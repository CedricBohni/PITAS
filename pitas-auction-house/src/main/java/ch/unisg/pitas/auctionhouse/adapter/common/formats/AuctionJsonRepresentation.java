package ch.unisg.pitas.auctionhouse.adapter.common.formats;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Used to expose a representation of the state of an auction through an interface.
 * <p>
 * Auction House. You should modify this class as you see fit!
 */

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AuctionJsonRepresentation {

    public static final String MEDIA_TYPE = "application/json";

    @NotNull
    private String auctionId;

    @NotNull
    private String jobType;

    private static final ObjectMapper MAPPER = new ObjectMapper().setSerializationInclusion(JsonInclude.Include.NON_NULL);

    public AuctionJsonRepresentation(Auction auction) {
        this.auctionId = auction.getAuctionId().value();
        this.jobType = auction.getJob().getJobType().value();
    }

    public static String serialize(Auction auction) throws JsonProcessingException {
        if (auction == null) {
            throw new IllegalArgumentException("Auction cannot be null.");
        }
        AuctionJsonRepresentation representation = new AuctionJsonRepresentation(auction);
        return MAPPER.writeValueAsString(representation);
    }
}
