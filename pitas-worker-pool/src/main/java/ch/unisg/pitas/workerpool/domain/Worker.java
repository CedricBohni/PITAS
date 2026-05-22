package ch.unisg.pitas.workerpool.domain;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import lombok.Value;

import java.util.UUID;

/**
 * This is a domain entity
 **/
public class Worker {
    public enum Status {
        FREE, BUSY, UNAVAILABLE
    }

    @Getter
    @NonNull
    private final WorkerId workerId;

    @Getter
    @NotNull
    private final WorkerName workerName;

    @Getter
    @NotNull
    private final WorkerType workerType;

    @Getter
    private final WorkerServiceOriginalURI workerServiceOriginalURI; //Externe URL auf Adder, Joker

    @Getter
    @Setter
    private WorkerStatus workerStatus;

    @Getter
    @Setter
    private InputData inputData;

    @Getter
    @Setter
    private OutputData outputData;

    private Worker(WorkerName workerName, WorkerType workerType, WorkerServiceOriginalURI workerServiceOriginalURI) throws NullPointerException {
        if (workerName == null || workerType == null) {
            throw new NullPointerException();
        }

        this.workerId = new WorkerId(UUID.randomUUID().toString());
        this.workerName = workerName;
        this.workerType = workerType;
        this.inputData = null;
        this.workerStatus = new WorkerStatus(Status.FREE);
        this.workerServiceOriginalURI = workerServiceOriginalURI;
    }

    //Constructor from repo
    public Worker(WorkerId workerId, WorkerName workerName, WorkerType workerType,
                  InputData input, OutputData output, WorkerServiceOriginalURI workerServiceOriginalURI, WorkerStatus workerStatus) throws NullPointerException {
        if (workerId == null || workerName == null || workerType == null) {
            throw new NullPointerException();
        }
        this.workerId = workerId;
        this.workerName = workerName;
        this.workerType = workerType;
        this.inputData = input;
        this.outputData = output;
        this.workerServiceOriginalURI = workerServiceOriginalURI;
        this.workerStatus = workerStatus;
    }

    public static Worker createWorkerWithNameAndTypeAndWorkerServiceOriginalURI(WorkerName name, WorkerType type, WorkerServiceOriginalURI workerServiceOriginalURI) {
        return new Worker(name, type, workerServiceOriginalURI);
    }

    //This is for recreating a worker from a repository.
    public static Worker createWithIdNameUriTypeInputOutputStatusProvider(WorkerId workerId,
                                                                          WorkerName workerName, WorkerType workerType, InputData input,
                                                                          OutputData output, WorkerServiceOriginalURI provider, WorkerStatus workerStatus) {
        return new Worker(workerId, workerName, workerType, input, output, provider, workerStatus);
    }


    @Value
    public static class WorkerId {
        String value;
    }

    @Value
    public static class WorkerName {
        String value;
    }

    @Value
    public static class WorkerType {
        String value;
    }

    @Value
    public static class WorkerServiceOriginalURI {
        String value;
    }

    @Value
    public static class WorkerStatus {
        Status value;
    }

    @Value
    public static class InputData {
        String value;
    }

    @Value
    public static class OutputData {
        String value;
    }
}
