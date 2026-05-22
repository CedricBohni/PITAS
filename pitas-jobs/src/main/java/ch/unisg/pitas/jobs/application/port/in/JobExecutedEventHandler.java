package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.jobs.domain.JobNotFoundError;

public interface JobExecutedEventHandler {

    boolean handleJobExecuted(JobExecutedEvent jobExecutedEvent) throws JobNotFoundError;
}
