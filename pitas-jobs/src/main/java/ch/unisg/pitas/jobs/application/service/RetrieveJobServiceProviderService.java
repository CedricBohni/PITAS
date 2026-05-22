package ch.unisg.pitas.jobs.application.service;

import ch.unisg.pitas.jobs.application.port.in.RetrieveJobServiceProviderQuery;
import ch.unisg.pitas.jobs.application.port.in.RetrieveJobServiceProviderUseCase;
import ch.unisg.pitas.jobs.application.port.out.LoadJobPort;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Retrieves the Service Provider of a Job
 */
@RequiredArgsConstructor
@Transactional
@Service("RetrieveJobServiceProvider")
public class RetrieveJobServiceProviderService implements RetrieveJobServiceProviderUseCase {

    private final LoadJobPort loadJobFromRepositoryPort;

    @Override
    public Job.ServiceProvider retrieveJobServiceProvider(JobList jobList, RetrieveJobServiceProviderQuery query) throws JobNotFoundError {
        try {
            Job job = jobList.retrieveJobById(query.getJobId());
            return job.getServiceProvider();

        } catch (JobNotFoundError e) {
            Job job = loadJobFromRepositoryPort.loadJob(query.getJobId(), jobList.getJobListName());
            jobList.addExistingJobToJobList(job);
            return job.getServiceProvider();
        }
    }
}
