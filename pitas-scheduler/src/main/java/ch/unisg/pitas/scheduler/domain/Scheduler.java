package ch.unisg.pitas.scheduler.domain;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;

/**
 * This is a domain entity
 **/
public class Scheduler {
    public enum Status {
        OPEN, ASSIGNED, RUNNING, EXECUTED, UNASSIGNED
    }

    @Getter
    @NotNull
    private final SchedulerId schedulerId;

    @Getter
    @NotNull
    private final SchedulerJobLocation schedulerJobLocation;

    @Getter
    @NotNull
    private final SchedulerType schedulerType;

    @Getter
    @Setter
    private SchedulerStatus schedulerStatus;

    @Getter
    private final SchedulerInputData schedulerInputData;

    @Getter
    private final Callback callback;

    @Getter
    @Setter
    private SchedulerOutputData schedulerOutputData;

    @Getter
    @Setter
    private SchedulerWorkerId schedulerWorkerId;

    private Scheduler(SchedulerJobLocation schedulerJobLocation, SchedulerType schedulerType, SchedulerInputData schedulerInputData, Callback callback) throws NullPointerException {
        if (schedulerJobLocation == null || schedulerType == null) {
            throw new NullPointerException();
        }

        String[] parsejobId = schedulerJobLocation.getValue().split("/");
        String jobId = parsejobId[parsejobId.length - 1];

        this.schedulerId = new SchedulerId(jobId);
        this.schedulerJobLocation = schedulerJobLocation;
        this.schedulerType = schedulerType;
        this.schedulerStatus = new SchedulerStatus(Status.OPEN);
        this.schedulerInputData = schedulerInputData;
        this.callback = callback;
    }

    //Constructor from repo
    public Scheduler(SchedulerId schedulerId, SchedulerJobLocation schedulerJobLocation, SchedulerType schedulerType, SchedulerStatus schedulerStatus, SchedulerInputData schedulerInputData,
                     SchedulerOutputData schedulerOutputData, Callback callback, SchedulerWorkerId schedulerWorkerId) throws NullPointerException {
        if (schedulerId == null || schedulerJobLocation == null || schedulerType == null) {
            throw new NullPointerException();
        }
        this.schedulerId = schedulerId;
        this.schedulerJobLocation = schedulerJobLocation;
        this.schedulerType = schedulerType;
        this.schedulerStatus = schedulerStatus;
        this.schedulerInputData = schedulerInputData;
        this.schedulerOutputData = schedulerOutputData;
        this.callback = callback;
        this.schedulerWorkerId = schedulerWorkerId;
    }


    public static Scheduler createSchedulerWithJobLocationAndType(SchedulerJobLocation schedulerJobLocation, SchedulerType schedulerType) {
        return new Scheduler(schedulerJobLocation, schedulerType, null, null);
    }

    public static Scheduler createSchedulerWithJobLocationAndTypeAndInput(SchedulerJobLocation schedulerJobLocation, SchedulerType schedulerType, SchedulerInputData schedulerInputData) {
        return new Scheduler(schedulerJobLocation, schedulerType, schedulerInputData, null);
    }

    public static Scheduler createSchedulerWithJobLocationAndTypeAndCallback(SchedulerJobLocation schedulerJobLocation, SchedulerType schedulerType, Callback callback) {
        return new Scheduler(schedulerJobLocation, schedulerType, null, callback);
    }

    public static Scheduler createSchedulerWithJobLocationAndTypeAndInputAndCallback(SchedulerJobLocation schedulerJobLocation, SchedulerType schedulerType, SchedulerInputData schedulerInputData, Callback callback) {
        return new Scheduler(schedulerJobLocation, schedulerType, schedulerInputData, callback);
    }

    //This is for recreating a job from a repository.
    public static Scheduler createWithIdJobLocationTypeInputOutputStatusWorkerIdCallback(SchedulerId schedulerId,
                                                                                         SchedulerJobLocation schedulerJobLocation, SchedulerType schedulerType, SchedulerInputData schedulerInputData,
                                                                                         SchedulerOutputData schedulerOutputData, SchedulerStatus schedulerStatus, SchedulerWorkerId schedulerWorkerId, Callback callback) {
        return new Scheduler(schedulerId, schedulerJobLocation, schedulerType, schedulerStatus, schedulerInputData, schedulerOutputData, callback, schedulerWorkerId);
    }


    @Value
    public static class SchedulerId {
        String value;
    }

    @Value
    public static class SchedulerJobLocation {
        String value;
    }

    @Value
    public static class SchedulerType {
        String value;
    }

    @Value
    public static class SchedulerStatus {
        Status value;
    }

    @Value
    public static class SchedulerWorkerId {
        String value;
    }

    @Value
    public static class SchedulerInputData {
        String value;
    }

    @Value
    public static class SchedulerOutputData {
        String value;
    }

    @Value
    public static class Callback {
        String value;
    }
}
