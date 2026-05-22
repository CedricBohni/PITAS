package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.jobs.domain.Job.JobId;
import ch.unisg.pitas.jobs.domain.Job.OutputData;
import ch.unisg.pitas.jobs.domain.Job.ServiceProvider;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Value;

@Value
public class JobExecutedEvent extends SelfValidating<JobExecutedEvent> {

    @NotNull
    private final JobId jobId;

    @Getter
    private final ServiceProvider serviceProvider;

    @Getter
    private final OutputData outputData;

    public JobExecutedEvent(JobId jobId, ServiceProvider serviceProvider, OutputData outputData) {
        this.jobId = jobId;
        this.serviceProvider = serviceProvider;
        this.outputData = outputData;

        this.validateSelf();
    }


}
