package ch.unisg.pitas.auctionhouse.adapter.common.formats;

import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuctionWinnerJsonRepresentation {
    public static final String MEDIA_TYPE = "application/auctioned-job+json";

    @NotNull
    private String jobId;

    @NotNull
    private String jobName;

    @NotNull
    private String jobType;

    private String inputData;

    @NotNull
    private int credits;

    @NotNull
    private String resultCallback;

    private static final ObjectMapper MAPPER = new ObjectMapper().setSerializationInclusion(JsonInclude.Include.NON_NULL);

    public AuctionWinnerJsonRepresentation(AuctionedJob auctionedJob, String callbackUri) {
        if (auctionedJob == null) {
            throw new IllegalArgumentException("AuctionedJob cannot be null");
        }
        this.jobId = auctionedJob.getJobId().value();
        this.jobName = auctionedJob.getJobName().value();
        this.jobType = auctionedJob.getJobType().value();
        this.inputData = auctionedJob.getInputData() != null ? auctionedJob.getInputData().value() : null;
        this.credits = auctionedJob.getCredits().value();
        this.resultCallback = callbackUri;
    }

    public static String serialize(AuctionedJob auctionedJob, String callbackUri) throws JsonProcessingException {
        if (auctionedJob == null || callbackUri == null) {
            throw new IllegalArgumentException("AuctionedJob and callbackUri cannot be null.");
        }
        AuctionWinnerJsonRepresentation representation = new AuctionWinnerJsonRepresentation(auctionedJob, callbackUri);
        return MAPPER.writeValueAsString(representation);
    }

    public static AuctionWinnerJsonRepresentation deserialize(String winnerString) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode data = mapper.readTree(winnerString);

        return mapper.treeToValue(data, AuctionWinnerJsonRepresentation.class);
    }
}
