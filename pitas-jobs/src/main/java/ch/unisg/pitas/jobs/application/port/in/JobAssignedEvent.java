package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.jobs.domain.Job;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Value;

@Value
public class JobAssignedEvent extends SelfValidating<JobAssignedEvent> {

    @NotNull
    private final Job.JobId jobId;

    @Getter
    private final Job.ServiceProvider serviceProvider;

    public JobAssignedEvent(Job.JobId jobId, Job.ServiceProvider serviceProvider) {
        this.jobId = jobId;
        this.serviceProvider = serviceProvider;

        this.validateSelf();
    }
}
