package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.jobs.domain.Job;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Value;

@Value
public class RetrieveJobsByStatusQuery extends SelfValidating<RetrieveJobsByStatusQuery> {

    @Getter
    private final Job.JobStatus status;

    public RetrieveJobsByStatusQuery(Job.JobStatus status) {
        this.status = status;
        this.validateSelf();
    }
}
