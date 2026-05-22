package ch.unisg.pitas.jobs.application.port.out;

import ch.unisg.pitas.jobs.domain.Job;

import java.util.List;

public interface LoadJobsPort {

    List<Job> loadJobs();

}
