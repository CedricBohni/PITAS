package ch.unisg.pitas.jobs.application.handler;

import ch.unisg.pitas.jobs.application.port.in.JobAssignedEvent;
import ch.unisg.pitas.jobs.application.port.in.JobAssignedEventHandler;
import ch.unisg.pitas.jobs.application.port.out.UpdateJobPort;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JobAssignedHandler implements JobAssignedEventHandler {

    @Autowired
    private JobList jobList;

    private final UpdateJobPort updateJobInRepositoryPort;

    @Override
    public boolean handleJobAssigned(JobAssignedEvent jobAssignedEvent) throws JobNotFoundError {

        boolean result = jobList.changeJobStatusToAssigned(jobAssignedEvent.getJobId(),
            jobAssignedEvent.getServiceProvider());

        if (result) {
            Job job = jobList.retrieveJobById(jobAssignedEvent.getJobId());
            updateJobInRepositoryPort.updateJob(job);
        }

        return result;
    }
}
