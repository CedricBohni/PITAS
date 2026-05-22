package ch.unisg.pitas.jobs.application.port.out;

import ch.unisg.pitas.jobs.domain.JobList;

public interface JobListLock {

    void lockJobList(JobList.JobListName jobListName);

    void releaseJobList(JobList.JobListName jobListName);

}
