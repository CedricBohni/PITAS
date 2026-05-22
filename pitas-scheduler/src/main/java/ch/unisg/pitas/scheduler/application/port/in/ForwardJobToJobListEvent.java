package ch.unisg.pitas.scheduler.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Value;

/**
 * Command for launching an auction in this auction house.
 */
@Value
public class ForwardJobToJobListEvent extends SelfValidating<ForwardJobToJobListEvent> {
    @NotNull
    private final String jobName;

    @NotNull
    private final String jobType;

    @NotNull
    private final String inputData;

    @NotNull
    private final int jobCredit;

    @NotNull
    private final String originalJobUri;

    /**
     * Constructs the launch auction command.
     */
    public ForwardJobToJobListEvent(String jobName, String jobType, String inputData, int jobCredit, String originalJobUri) {
        this.jobName = jobName;
        this.jobType = jobType;
        this.inputData = inputData;
        this.jobCredit = jobCredit;
        this.originalJobUri = originalJobUri;

        this.validateSelf();
    }
}
