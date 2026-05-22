package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.jobs.domain.Job;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Value;

@Value
public class JobStartedEvent extends SelfValidating<JobStartedEvent> {

    @NotNull
    private final Job.JobId jobId;

    @Getter
    private final Job.ServiceProvider serviceProvider;

    public JobStartedEvent(Job.JobId jobId, Job.ServiceProvider serviceProvider) {
        this.jobId = jobId;
        this.serviceProvider = serviceProvider;

        this.validateSelf();
    }


}
