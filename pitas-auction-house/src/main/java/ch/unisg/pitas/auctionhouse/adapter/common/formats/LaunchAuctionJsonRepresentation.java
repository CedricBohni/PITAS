package ch.unisg.pitas.auctionhouse.adapter.common.formats;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LaunchAuctionJsonRepresentation {

    public static final String MEDIA_TYPE = "application/auction-create+json";

    @NotNull
    private String jobId;

    @NotNull
    private String jobName;

    @NotNull
    private String jobType;

    @NotNull
    private Integer credits;

    private String inputData;

    private Integer deadline;

}
