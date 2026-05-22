package ch.unisg.pitas.jobs.application.service;

import ch.unisg.pitas.jobs.application.port.out.JobListLock;
import ch.unisg.pitas.jobs.domain.JobList;
import org.springframework.stereotype.Component;

@Component
public class NoOpJobListLock implements JobListLock {

    @Override
    public void lockJobList(JobList.JobListName jobListName) {
        //do nothing
    }

    @Override
    public void releaseJobList(JobList.JobListName jobListName) {
        //do nothing
    }
}
