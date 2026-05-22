package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.jobs.domain.JobNotFoundError;

public interface JobUnassignedEventHandler {

    boolean handleJobUnassigned(JobUnassignedEvent jobUnassignedEvent) throws JobNotFoundError;
}
