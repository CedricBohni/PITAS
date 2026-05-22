package ch.unisg.pitas.jobs.application.port.out;

import ch.unisg.pitas.jobs.domain.Job;

public interface AddJobPort {

    void addJob(Job job);

}
