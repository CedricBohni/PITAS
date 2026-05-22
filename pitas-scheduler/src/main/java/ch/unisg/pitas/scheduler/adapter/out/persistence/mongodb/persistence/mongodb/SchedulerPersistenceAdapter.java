package ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb.persistence.mongodb;

import ch.unisg.pitas.scheduler.application.port.out.AddSchedulerPort;
import ch.unisg.pitas.scheduler.application.port.out.LoadSchedulerPort;
import ch.unisg.pitas.scheduler.application.port.out.UpdateSchedulerPort;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;
import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SchedulerPersistenceAdapter implements
    AddSchedulerPort,
    UpdateSchedulerPort,
    LoadSchedulerPort {

    @Autowired
    private final SchedulerRepository schedulerRepository;

    private final SchedulerMapper schedulerMapper;

    /**
     * adds a new scheduler to the database
     *
     * @param scheduler the scheduler that is to be added
     */
    @Override
    public void addScheduler(Scheduler scheduler) {
        MongoSchedulerDocument mongoSchedulerDocument = schedulerMapper.mapToMongoDocument(scheduler);
        schedulerRepository.insert(mongoSchedulerDocument);
    }

    /**
     * updates a scheduler in the database
     *
     * @param scheduler the scheduler that is to be updated
     */
    @Override
    public void updateScheduler(Scheduler scheduler) {
        MongoSchedulerDocument mongoSchedulerDocument = schedulerMapper.mapToMongoDocument(scheduler);
        schedulerRepository.save(mongoSchedulerDocument);
    }

    /**
     * Gets a scheduler from the database for the usage in the application
     *
     * @param schedulerId       the id of the Scheduler that is to be needed in the application
     * @param schedulerListName the SchedulerList that contains the Scheduler
     * @return the Scheduler with the schedulerId in the schedulerList
     * @throws SchedulerNotFoundError
     */
    @Override
    public Scheduler loadScheduler(Scheduler.SchedulerId schedulerId, SchedulerList.SchedulerListName schedulerListName) throws SchedulerNotFoundError {
        MongoSchedulerDocument mongoSchedulerDocument = schedulerRepository.findBySchedulerId(schedulerId.getValue(), schedulerListName.getValue());
        if (mongoSchedulerDocument == null) {
            throw new SchedulerNotFoundError();
        }
        Scheduler scheduler = schedulerMapper.mapToDomainEntity(mongoSchedulerDocument);
        return scheduler;
    }
}
