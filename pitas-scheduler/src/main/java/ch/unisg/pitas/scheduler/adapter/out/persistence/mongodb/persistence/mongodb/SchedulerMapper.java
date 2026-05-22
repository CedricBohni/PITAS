package ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb.persistence.mongodb;

import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SchedulerMapper {

    @Autowired
    private SchedulerList schedulerList;

    /**
     * Converts a MongoSchedulerDocument of the database to a Scheduler entity for the usage in the application
     *
     * @param scheduler the MongoSchedulerDocument that is to be used in the application
     * @return Scheduler Entity extracted from the MongoSchedulerDocument
     */
    Scheduler mapToDomainEntity(MongoSchedulerDocument scheduler) {
        return Scheduler.createWithIdJobLocationTypeInputOutputStatusWorkerIdCallback(
            new Scheduler.SchedulerId(scheduler.schedulerId),
            new Scheduler.SchedulerJobLocation(scheduler.schedulerJobLocation),
            new Scheduler.SchedulerType(scheduler.schedulerType),
            new Scheduler.SchedulerInputData(scheduler.schedulerInputData),
            new Scheduler.SchedulerOutputData(scheduler.schedulerOutputData),
            new Scheduler.SchedulerStatus(Scheduler.Status.valueOf(scheduler.schedulerStatus)),
            new Scheduler.SchedulerWorkerId(scheduler.schedulerWorkerId),
            new Scheduler.Callback(scheduler.callback)
        );
    }

    /**
     * converts a Scheduler entity to a MongoSchedulerDocument for the storage in the database
     *
     * @param scheduler the scheduler that is to be used in the database
     * @return MongoSchedulerDocument representing a scheduler in the database
     */
    MongoSchedulerDocument mapToMongoDocument(Scheduler scheduler) {


        String schedulerWorkerId =
            (scheduler.getSchedulerWorkerId() == null) ? ""
                : scheduler.getSchedulerWorkerId().getValue();

        String schedulerInputData =
            (scheduler.getSchedulerInputData() == null) ? ""
                : scheduler.getSchedulerInputData().getValue();

        String schedulerOutputData =
            (scheduler.getSchedulerOutputData() == null) ? ""
                : scheduler.getSchedulerOutputData().getValue();

        String callback =
            (scheduler.getCallback() == null) ? ""
                : scheduler.getCallback().getValue();

        return new MongoSchedulerDocument(
            scheduler.getSchedulerId().getValue(),
            scheduler.getSchedulerJobLocation().getValue(),
            scheduler.getSchedulerType().getValue(),
            schedulerInputData,
            schedulerOutputData,
            scheduler.getSchedulerStatus().getValue().toString(),
            schedulerWorkerId,
            callback,
            schedulerList.getSchedulerListName().getValue()
        );
    }
}
