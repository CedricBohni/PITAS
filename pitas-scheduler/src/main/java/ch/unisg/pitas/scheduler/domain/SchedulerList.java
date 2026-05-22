package ch.unisg.pitas.scheduler.domain;

import lombok.Getter;
import lombok.Value;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.List;


@Component
@Getter
public class SchedulerList {

    @Getter
    private final SchedulerListName schedulerListName;

    @Getter
    private final ListOfScheduler listOfScheduler;

    public SchedulerList() {
        this.schedulerListName = new SchedulerListName("pitas-scheduler-tutors");
        this.listOfScheduler = new ListOfScheduler(new LinkedList<>());
    }

    //Note: Here we could add some sophisticated invariants/business rules that the aggregate root checks
    public Scheduler addNewSchedulerWithJobLocationAndType(Scheduler.SchedulerJobLocation jobLocation, Scheduler.SchedulerType type) {
        Scheduler newScheduler = Scheduler.createSchedulerWithJobLocationAndType(jobLocation, type);
        this.addNewSchedulerToList(newScheduler);

        return newScheduler;
    }

    public Scheduler addNewSchedulerWithJobLocationAndTypeAndInput(Scheduler.SchedulerJobLocation jobLocation, Scheduler.SchedulerType type, Scheduler.SchedulerInputData input) {
        Scheduler newScheduler = Scheduler.createSchedulerWithJobLocationAndTypeAndInput(jobLocation, type, input);
        this.addNewSchedulerToList(newScheduler);

        return newScheduler;
    }

    public Scheduler addNewSchedulerWithJobLocationAndTypeAndCallback(Scheduler.SchedulerJobLocation jobLocation, Scheduler.SchedulerType type, Scheduler.Callback callback) {
        Scheduler newScheduler = Scheduler.createSchedulerWithJobLocationAndTypeAndCallback(jobLocation, type, callback);
        this.addNewSchedulerToList(newScheduler);

        return newScheduler;
    }

    public Scheduler addNewSchedulerWithJobLocationAndTypeAndInputAndCallback(Scheduler.SchedulerJobLocation jobLocation, Scheduler.SchedulerType type, Scheduler.SchedulerInputData input, Scheduler.Callback callback) {
        Scheduler newScheduler = Scheduler.createSchedulerWithJobLocationAndTypeAndInputAndCallback(jobLocation, type, input, callback);
        this.addNewSchedulerToList(newScheduler);

        return newScheduler;
    }

    public boolean addExistingSchedulerToSchedulerList(Scheduler existingScheduler) {
        listOfScheduler.value.add(existingScheduler);
        return true;
    }

    private void addNewSchedulerToList(Scheduler newScheduler) {
        listOfScheduler.value.add(newScheduler);
    }

    public Scheduler retrieveSchedulerById(Scheduler.SchedulerId id)
        throws SchedulerNotFoundError {

        for (Scheduler scheduler : listOfScheduler.value) {
            if (scheduler.getSchedulerId().getValue().equalsIgnoreCase(id.getValue())) {
                return scheduler;
            }
        }
        throw new SchedulerNotFoundError();
    }

    public boolean changeSchedulerStatusToOpen(Scheduler.SchedulerId id)
        throws SchedulerNotFoundError {
        return changeSchedulerStatus(id, new Scheduler.SchedulerStatus(Scheduler.Status.OPEN), null, null);
    }

    public boolean changeSchedulerStatusToAssigned(Scheduler.SchedulerId schedulerId, Scheduler.SchedulerWorkerId schedulerWorkerId)
        throws SchedulerNotFoundError {
        return changeSchedulerStatus(schedulerId, new Scheduler.SchedulerStatus(Scheduler.Status.ASSIGNED), schedulerWorkerId, null);
    }

    public boolean changeSchedulerStatusToUnassigned(Scheduler.SchedulerId schedulerId)
        throws SchedulerNotFoundError {
        return changeSchedulerStatus(schedulerId, new Scheduler.SchedulerStatus(Scheduler.Status.UNASSIGNED), null, null);
    }

    public boolean changeSchedulerStatusToRunning(Scheduler.SchedulerId id, Scheduler.SchedulerWorkerId schedulerWorkerId)
        throws SchedulerNotFoundError {
        return changeSchedulerStatus(id, new Scheduler.SchedulerStatus(Scheduler.Status.RUNNING), schedulerWorkerId, null);
    }

    public boolean changeSchedulerStatusToExecuted(Scheduler.SchedulerId id, Scheduler.SchedulerWorkerId schedulerWorkerId,
                                                   Scheduler.SchedulerOutputData outputData) throws SchedulerNotFoundError {
        return changeSchedulerStatus(id, new Scheduler.SchedulerStatus(Scheduler.Status.EXECUTED), schedulerWorkerId, outputData);
    }

    private boolean changeSchedulerStatus(Scheduler.SchedulerId id, Scheduler.SchedulerStatus status, Scheduler.SchedulerWorkerId workerId,
                                          Scheduler.SchedulerOutputData outputData) throws SchedulerNotFoundError {
        Scheduler scheduler = retrieveSchedulerById(id);
        scheduler.setSchedulerStatus(status);
        if (outputData != null) {
            scheduler.setSchedulerOutputData(outputData);
        }

        if (workerId != null) {
            scheduler.setSchedulerWorkerId(workerId);
        }

        return true;
    }

    @Value
    public static class SchedulerListName {
        private String value;
    }

    @Value
    public static class ListOfScheduler {
        private List<Scheduler> value;
    }
}
