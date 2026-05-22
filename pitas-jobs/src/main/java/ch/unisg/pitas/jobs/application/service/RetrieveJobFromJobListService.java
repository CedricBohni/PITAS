package ch.unisg.pitas.jobs.application.service;

import ch.unisg.pitas.jobs.application.port.in.RetrieveJobFromJobListQuery;
import ch.unisg.pitas.jobs.application.port.in.RetrieveJobFromJobListUseCase;
import ch.unisg.pitas.jobs.application.port.out.LoadJobPort;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional
@Service("RetrieveJobFromJobList")
public class RetrieveJobFromJobListService implements RetrieveJobFromJobListUseCase {

    private final LoadJobPort loadJobFromRepositoryPort;

    @Override
    public Job retrieveJobFromJobList(JobList jobList, RetrieveJobFromJobListQuery query) throws JobNotFoundError {

        // Check if it is in the job list in memory
        try {
            Job job = jobList.retrieveJobById(query.getJobId());
            return job;
        } catch (JobNotFoundError e) {
            // Check if it is in the repo instead (not loaded) and add to current job list
            Job job = loadJobFromRepositoryPort.loadJob(query.getJobId(), jobList.getJobListName());
            jobList.addExistingJobToJobList(job);
            return job;
        }
    }
}
