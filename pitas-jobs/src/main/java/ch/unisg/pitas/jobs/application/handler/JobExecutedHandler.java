package ch.unisg.pitas.jobs.application.handler;

import ch.unisg.pitas.jobs.application.port.in.JobExecutedEvent;
import ch.unisg.pitas.jobs.application.port.in.JobExecutedEventHandler;
import ch.unisg.pitas.jobs.application.port.out.UpdateJobPort;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JobExecutedHandler implements JobExecutedEventHandler {

    @Autowired
    private JobList jobList;

    private final UpdateJobPort updateJobInRepositoryPort;

    @Override
    public boolean handleJobExecuted(JobExecutedEvent jobExecutedEvent) {

        try {
            boolean changed = jobList.changeJobStatusToExecuted(jobExecutedEvent.getJobId(), jobExecutedEvent.getServiceProvider(),
                jobExecutedEvent.getOutputData());
            if (changed) {
                Job job = jobList.retrieveJobById(jobExecutedEvent.getJobId());
                updateJobInRepositoryPort.updateJob(job);
            }
            return changed;

        } catch (JobNotFoundError e) {
            throw new RuntimeException(e);
        }
    }
}
