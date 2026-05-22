package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.jobs.domain.Job;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Value;

@Value
public class AddNewJobToJobListCommand extends SelfValidating<AddNewJobToJobListCommand> {

    @NotNull
    private final Job.JobName jobName;

    @Getter
    private final Job.OriginalJobUri originalJobUri;

    @NotNull
    private final Job.JobType jobType;

    @NotNull
    private final Job.JobCredit jobCredit;

    @Getter
    private final Job.InputData jobInput;

    public AddNewJobToJobListCommand(Job.JobName jobName, Job.OriginalJobUri originalJobUri,
                                     Job.JobType jobType, Job.JobCredit jobCredit, Job.InputData input) {
        this.jobName = jobName;
        this.originalJobUri = originalJobUri;
        this.jobType = jobType;
        this.jobCredit = jobCredit;
        this.jobInput = input;

        this.validateSelf();
    }
}
