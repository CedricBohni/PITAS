package ch.unisg.pitas.scheduler.application.service;

import ch.unisg.pitas.scheduler.application.port.in.AssignWorkerToSchedulerCommand;
import ch.unisg.pitas.scheduler.application.port.in.AssignWorkerToSchedulerUseCase;
import ch.unisg.pitas.scheduler.application.port.out.*;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;
import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional
@Service("AssignWorkerService")
public class AssignWorkerToSchedulerService implements AssignWorkerToSchedulerUseCase {

    private final JobAssignedEventPort jobAssignedEventPort;

    private final WorkerAssignedEventPort workerAssignedEventPort;

    private final UpdateSchedulerPort updateSchedulerPort;

    private final StartAuctionEventPort startAuctionEventPort;

    /**
     * Assigns a worker to a scheduler and updates its status and sends status updates to jobs and the worker-pool.
     * <p>
     * This method assigns a worker to the specified scheduler in the {@link AssignWorkerToSchedulerCommand}.
     * It updates the scheduler's status to "assigned" if the worker ID is provided, then updates the scheduler
     * in the repository. Once the worker is assigned, both a {@link JobAssignedEvent} and a {@link WorkerAssignedEvent}
     * are published.
     *
     * @param schedulerList the list containing the schedulers to which the worker will be assigned
     * @param command       the command containing the scheduler and workerId for assignment
     */
    @Override
    public void assignWorker(SchedulerList schedulerList, AssignWorkerToSchedulerCommand command) throws SchedulerNotFoundError {

        Scheduler scheduler = command.getScheduler();

        if (command.getSchedulerWorkerId().getValue() != null) {

            boolean assigned = schedulerList.changeSchedulerStatusToAssigned(scheduler.getSchedulerId(), command.getSchedulerWorkerId());

            if (assigned) {

                scheduler = schedulerList.retrieveSchedulerById(scheduler.getSchedulerId());
                updateSchedulerPort.updateScheduler(scheduler);

                JobAssignedEvent jobAssignedEvent = new JobAssignedEvent(scheduler.getSchedulerJobLocation(), scheduler.getSchedulerWorkerId());
                jobAssignedEventPort.publishJobAssignedEvent(jobAssignedEvent);

                WorkerAssignedEvent workerAssignedEvent = new WorkerAssignedEvent(scheduler.getSchedulerId(), scheduler.getSchedulerWorkerId(), scheduler.getSchedulerInputData());
                workerAssignedEventPort.publishWorkerAssignedEvent(workerAssignedEvent);

            }
        } else {
            StartAuctionEvent startAuctionEvent = new StartAuctionEvent(scheduler.getSchedulerJobLocation(), scheduler.getSchedulerType());
            startAuctionEventPort.publishStartAuctionEvent(startAuctionEvent);
        }
    }
}
