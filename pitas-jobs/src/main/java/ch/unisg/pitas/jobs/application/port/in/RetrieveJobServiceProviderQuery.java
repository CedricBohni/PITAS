package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.jobs.domain.Job;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Value;

@Value
public class RetrieveJobServiceProviderQuery extends SelfValidating<RetrieveJobServiceProviderQuery> {

    @NotNull
    @Getter
    private final Job.JobId jobId;

    public RetrieveJobServiceProviderQuery(Job.JobId jobId) {
        this.jobId = jobId;
        this.validateSelf();
    }


}
