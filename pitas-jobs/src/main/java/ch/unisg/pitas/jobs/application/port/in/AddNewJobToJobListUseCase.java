package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.jobs.domain.JobList;

public interface AddNewJobToJobListUseCase {
    String addNewJobToJobList(JobList jobList, AddNewJobToJobListCommand command);
}
