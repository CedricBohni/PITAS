package ch.unisg.pitas.jobs.application.handler;

import ch.unisg.pitas.jobs.application.port.in.JobStartedEvent;
import ch.unisg.pitas.jobs.application.port.in.JobStartedEventHandler;
import ch.unisg.pitas.jobs.application.port.out.UpdateJobPort;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JobStartedHandler implements JobStartedEventHandler {

    @Autowired
    private JobList jobList;

    private final UpdateJobPort updateJobInRepositoryPort;

    @Override
    public boolean handleJobStarted(JobStartedEvent jobStartedEvent) {

        try {
            boolean changed = jobList.changeJobStatusToRunning(jobStartedEvent.getJobId(), jobStartedEvent.getServiceProvider());

            if (changed) {
                Job job = jobList.retrieveJobById(jobStartedEvent.getJobId());
                updateJobInRepositoryPort.updateJob(job);
            }
            return changed;

        } catch (JobNotFoundError e) {
            throw new RuntimeException(e);
        }
    }
}
