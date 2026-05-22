package ch.unisg.pitas.jobs.application.service;

import ch.unisg.pitas.jobs.application.port.out.LoadJobsPort;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RepositoryLoaderService implements CommandLineRunner {

    private final LoadJobsPort loadJobsPort;

    @Autowired
    private JobList jobList;

    @Override
    public void run(String... args) throws Exception {
        // Load initial data from db
        for (Job job : loadJobsPort.loadJobs()) {
            jobList.addExistingJobToJobList(job);
        }
    }

}
