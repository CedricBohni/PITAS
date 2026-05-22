package ch.unisg.pitas.jobs.application.handler;

import ch.unisg.pitas.jobs.application.port.in.JobAssignedEvent;
import ch.unisg.pitas.jobs.application.port.in.JobAssignedEventHandler;
import ch.unisg.pitas.jobs.application.port.in.JobUnassignedEvent;
import ch.unisg.pitas.jobs.application.port.in.JobUnassignedEventHandler;
import ch.unisg.pitas.jobs.application.port.out.UpdateJobPort;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JobUnassignedHandler implements JobUnassignedEventHandler {

    @Autowired
    private JobList jobList;

    private final UpdateJobPort updateJobInRepositoryPort;

    @Override
    public boolean handleJobUnassigned(JobUnassignedEvent jobUnassignedEvent) throws JobNotFoundError {

        boolean result = jobList.changeJobStatusToUnassigned(jobUnassignedEvent.getJobId(),
            jobUnassignedEvent.getServiceProvider());

        if (result) {
            Job job = jobList.retrieveJobById(jobUnassignedEvent.getJobId());
            updateJobInRepositoryPort.updateJob(job);
        }

        return result;
    }
}
