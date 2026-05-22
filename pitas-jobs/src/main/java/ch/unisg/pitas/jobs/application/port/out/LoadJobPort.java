package ch.unisg.pitas.jobs.application.port.out;

import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;

public interface LoadJobPort {

    Job loadJob(Job.JobId jobId, JobList.JobListName jobListName) throws JobNotFoundError;

}
