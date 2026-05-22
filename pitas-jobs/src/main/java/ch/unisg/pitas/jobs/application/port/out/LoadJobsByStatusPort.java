package ch.unisg.pitas.jobs.application.port.out;

import ch.unisg.pitas.jobs.domain.Job;

import java.util.List;

public interface LoadJobsByStatusPort {

    List<Job> loadJobsByStatus(Job.JobStatus status);

}
