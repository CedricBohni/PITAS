package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;

import java.util.List;

public interface RetrieveJobsByStatusUseCase {

    List<Job> retrieveJobByStatus(JobList jobList, RetrieveJobsByStatusQuery query);

}
