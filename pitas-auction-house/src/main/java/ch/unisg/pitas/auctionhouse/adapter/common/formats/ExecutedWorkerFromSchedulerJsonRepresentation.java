package ch.unisg.pitas.auctionhouse.adapter.common.formats;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * To notify a foreign auction house that a new auction was created, the auction
 * house must HTTP post to the auction house with the job type as the path.
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ExecutedWorkerFromSchedulerJsonRepresentation {
    public static final String MEDIA_TYPE = "application/executed-job+json";

    @NotNull
    private String auctionId;

    @NotNull
    private String outputData;

    @NotNull
    private String resultCallback;

}
