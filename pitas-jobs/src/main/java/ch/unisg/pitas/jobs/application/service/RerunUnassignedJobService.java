package ch.unisg.pitas.jobs.application.service;

import ch.unisg.pitas.jobs.application.port.in.AddNewJobToJobListCommand;
import ch.unisg.pitas.jobs.application.port.in.AddNewJobToJobListUseCase;
import ch.unisg.pitas.jobs.application.port.out.*;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service("RerunUnassignedJobService")
public class RerunUnassignedJobService {
    private static final Logger LOGGER = LogManager.getLogger(RerunUnassignedJobService.class);

    private final NewJobAddedEventPort newJobAddedEventPort;

    private final LoadJobsByStatusPort loadJobsByStatusPort;

    @Autowired
    private JobList jobList;

    private final UpdateJobPort updateJobInRepositoryPort;

    @Scheduled(initialDelay = 120000, fixedDelay = 1200000)
    public void rerunUnassignedJobs() {
        LOGGER.info("rerunning all unassigned Jobs");

        List<Job> jobs = loadJobsByStatusPort.loadJobsByStatus(new Job.JobStatus(Job.Status.UNASSIGNED));

        for (Job job : jobs) {
            try {
                jobList.addExistingJobToJobList(job);
                boolean result = jobList.changeJobStatusToOpen(job.getJobId());
                if (result) {
                    Job updatedJob = jobList.retrieveJobById(job.getJobId());
                    updateJobInRepositoryPort.updateJob(updatedJob);

                    updateJobInRepositoryPort.updateJob(updatedJob);
                    NewJobAddedEvent jobEvent = new NewJobAddedEvent(updatedJob.getJobId(), updatedJob.getJobType(), updatedJob.getJobStatus(), updatedJob.getInputData(),
                        updatedJob.getOriginalJobUri(), jobList.getJobListName());
                    newJobAddedEventPort.publishNewJobAddedEvent(jobEvent);
                }
            } catch (JobNotFoundError e){
                LOGGER.error("Job not found but job retrieved from repository");
            }
        }
    }
}
