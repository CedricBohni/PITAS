package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.jobs.domain.JobNotFoundError;

public interface JobStartedEventHandler {

    boolean handleJobStarted(JobStartedEvent jobStartedEvent) throws JobNotFoundError;
}
