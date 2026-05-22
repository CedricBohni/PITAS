package ch.unisg.pitas.scheduler.application.service;

import ch.unisg.pitas.scheduler.application.port.in.AddNewJobToSchedulerListCommand;
import ch.unisg.pitas.scheduler.application.port.in.AddNewJobToSchedulerListUseCase;
import ch.unisg.pitas.scheduler.application.port.out.*;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;
import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional
@Service("AddNewJobService")
public class AddNewJobToSchedulerListService implements AddNewJobToSchedulerListUseCase {
    private static final Logger logger = LogManager.getLogger(AddNewJobToSchedulerListService.class);

    private final AddSchedulerPort addSchedulerToRepositoryPort;

    private final FindWorkerForSchedulerQueryPort findWorkerQueryPort;

    private final LoadSchedulerPort loadSchedulerPort;

    private final UpdateSchedulerPort updateSchedulerPort;

    /**
     * Creates a new scheduler for a new job in the scheduler list.
     * <p>
     * Calls via the port the {@link AssignWorkerToSchedulerService} if a suitable worker was found in the worker-pool.
     *
     * @param schedulerList the list to which the new scheduler will be added
     * @param command       the command containing the jobLocation, Type and potential Input data needed to create a new scheduler
     * @return the schedulerId as String
     */
    @Override
    public Scheduler.SchedulerId addNewJobToSchedulerList(SchedulerList schedulerList, AddNewJobToSchedulerListCommand command) {

        Scheduler scheduler;
        try {
            logger.info("check if scheduler already exist for the job");

            String[] parsejobId = command.getSchedulerJobLocation().getValue().split("/");

            String jobId = parsejobId[parsejobId.length - 1];

            scheduler = loadSchedulerPort.loadScheduler(new Scheduler.SchedulerId(jobId), schedulerList.getSchedulerListName());

            logger.info("Found existing Scheduler: {}", jobId);
            schedulerList.addExistingSchedulerToSchedulerList(scheduler);

            boolean changed = schedulerList.changeSchedulerStatusToOpen(scheduler.getSchedulerId());

            if (changed) {
                scheduler = schedulerList.retrieveSchedulerById(scheduler.getSchedulerId());
                updateSchedulerPort.updateScheduler(scheduler);

                logger.info("Updated existing Scheduler: {}", jobId);
            }

        } catch (SchedulerNotFoundError e) {
            logger.info("creating new scheduler {}", command.getSchedulerJobLocation().getValue());

            if (command.getCallback() != null) {
                if (command.getSchedulerInputData() != null) {
                    scheduler = schedulerList.addNewSchedulerWithJobLocationAndTypeAndInputAndCallback(command.getSchedulerJobLocation(), command.getSchedulerType(), command.getSchedulerInputData(), command.getCallback());
                } else {
                    scheduler = schedulerList.addNewSchedulerWithJobLocationAndTypeAndCallback(command.getSchedulerJobLocation(), command.getSchedulerType(), command.getCallback());
                }
            } else {
                if (command.getSchedulerInputData() != null) {
                    scheduler = schedulerList.addNewSchedulerWithJobLocationAndTypeAndInput(command.getSchedulerJobLocation(), command.getSchedulerType(), command.getSchedulerInputData());
                } else {
                    scheduler = schedulerList.addNewSchedulerWithJobLocationAndType(command.getSchedulerJobLocation(), command.getSchedulerType());
                }
            }

            addSchedulerToRepositoryPort.addScheduler(scheduler);
        }

        FindWorkerForSchedulerQuery findWorkerForSchedulerQuery = new FindWorkerForSchedulerQuery(scheduler);

        findWorkerQueryPort.publishFindWorkerForSchedulerQuery(findWorkerForSchedulerQuery);

        return scheduler.getSchedulerId();
    }
}
