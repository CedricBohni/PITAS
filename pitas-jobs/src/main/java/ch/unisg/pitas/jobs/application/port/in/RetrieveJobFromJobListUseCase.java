package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;

public interface RetrieveJobFromJobListUseCase {
    Job retrieveJobFromJobList(JobList jobList, RetrieveJobFromJobListQuery query) throws JobNotFoundError;
}
