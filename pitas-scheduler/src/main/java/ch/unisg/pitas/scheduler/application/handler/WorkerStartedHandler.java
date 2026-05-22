package ch.unisg.pitas.scheduler.application.handler;


import ch.unisg.pitas.scheduler.application.port.in.WorkerStartedEvent;
import ch.unisg.pitas.scheduler.application.port.in.WorkerStartedEventHandler;
import ch.unisg.pitas.scheduler.application.port.out.JobStartedEvent;
import ch.unisg.pitas.scheduler.application.port.out.JobStartedEventPort;
import ch.unisg.pitas.scheduler.application.port.out.UpdateSchedulerPort;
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
public class WorkerStartedHandler implements WorkerStartedEventHandler {

    private static final Logger LOGGER = LogManager.getLogger(WorkerStartedHandler.class);

    @Autowired
    private SchedulerList schedulerList;

    private final JobStartedEventPort jobStartedEventPort;

    private final UpdateSchedulerPort updateSchedulerPort;

    /**
     * Updates the scheduler to RUNNING and then sends an update event to jobs.
     *
     * @param workerStartedEvent containing the schedulerId and the workerId.
     */
    @Override
    public void handleWorkerStarted(WorkerStartedEvent workerStartedEvent) {

        LOGGER.info("Changing scheduler to Running: " + workerStartedEvent.getSchedulerId());

        Scheduler scheduler;
        try {
            boolean changed = schedulerList.changeSchedulerStatusToRunning(workerStartedEvent.getSchedulerId(), workerStartedEvent.getSchedulerWorkerId());

            if (changed) {
                scheduler = schedulerList.retrieveSchedulerById(workerStartedEvent.getSchedulerId());
                updateSchedulerPort.updateScheduler(scheduler);

                LOGGER.info("Updated scheduler to Running: " + workerStartedEvent.getSchedulerId());

                jobStartedEventPort.publishJobStartedEvent(new JobStartedEvent(scheduler.getSchedulerJobLocation(), scheduler.getSchedulerWorkerId()));
            }

        } catch (SchedulerNotFoundError e) {
            throw new RuntimeException(e);
        }
    }
}
