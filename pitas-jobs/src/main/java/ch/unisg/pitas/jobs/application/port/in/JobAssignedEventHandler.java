package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.jobs.domain.JobNotFoundError;

public interface JobAssignedEventHandler {

    boolean handleJobAssigned(JobAssignedEvent jobAssignedEvent) throws JobNotFoundError;
}
