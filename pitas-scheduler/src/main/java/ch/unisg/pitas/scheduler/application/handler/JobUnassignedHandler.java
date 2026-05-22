package ch.unisg.pitas.scheduler.application.handler;


import ch.unisg.pitas.scheduler.application.port.in.SchedulerUnassignedEvent;
import ch.unisg.pitas.scheduler.application.port.in.SchedulerUnassignedEventHandler;
import ch.unisg.pitas.scheduler.application.port.in.WorkerStartedEvent;
import ch.unisg.pitas.scheduler.application.port.in.WorkerStartedEventHandler;
import ch.unisg.pitas.scheduler.application.port.out.*;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;
import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
@RequiredArgsConstructor
public class JobUnassignedHandler implements SchedulerUnassignedEventHandler {

    private static final Logger LOGGER = LogManager.getLogger(JobUnassignedHandler.class);

    @Autowired
    private SchedulerList schedulerList;

    private final JobUnassignedEventPort jobunassignedEventPort;

    private final UpdateSchedulerPort updateSchedulerPort;

    /**
     * Updates the scheduler to RUNNING and then sends an update event to jobs.
     *
     * @param schedulerUnassignedEvent containing the schedulerId and the workerId.
     */
    @Override
    public void handleSchedulerUnassignedEvent(SchedulerUnassignedEvent schedulerUnassignedEvent) throws SchedulerNotFoundError {
        LOGGER.info("Changing scheduler to Unassign: {}", schedulerUnassignedEvent.getSchedulerId());

        Scheduler scheduler;
        try {
            boolean changed = schedulerList.changeSchedulerStatusToUnassigned(schedulerUnassignedEvent.getSchedulerId());

            if (changed) {
                scheduler = schedulerList.retrieveSchedulerById(schedulerUnassignedEvent.getSchedulerId());
                updateSchedulerPort.updateScheduler(scheduler);

                LOGGER.info("Updated scheduler to Unassigned: {}", schedulerUnassignedEvent.getSchedulerId());

                jobunassignedEventPort.publishJobUnassignedEvent(new JobUnassignedEvent(scheduler.getSchedulerJobLocation(), null));
            }

        } catch (Exception e) {
            LOGGER.info("Unassigning scheduler failed:");
            throw new RuntimeException(e);
        }
    }
}
